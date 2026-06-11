package io.wolke.cardisk.engine;

import io.wolke.cardisk.annotation.Cardisk;
import io.wolke.cardisk.annotation.Screen;
import io.wolke.cardisk.context.CardiskContext;
import io.wolke.cardisk.model.EndScreen;
import io.wolke.cardisk.model.InputScreen;
import io.wolke.cardisk.model.Menu;
import io.wolke.cardisk.model.UssdResult;
import io.wolke.cardisk.session.SessionData;
import io.wolke.cardisk.session.SessionStore;
import io.wolke.cardisk.xml.UssdRequest;
import io.wolke.cardisk.xml.UssdResponse;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.spi.CreationalContext;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.spi.Bean;
import jakarta.enterprise.inject.spi.BeanManager;
import jakarta.inject.Inject;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Core Cardisk engine.
 *
 * <p>On startup, scans all CDI beans annotated with {@link Cardisk} and registers
 * their {@link Screen}-annotated methods as route handlers.
 *
 * <p>On each request:
 * <ol>
 *   <li>Resolves or creates the session</li>
 *   <li>Determines which route to invoke</li>
 *   <li>Calls the matching {@link Screen} handler</li>
 *   <li>Converts the {@link UssdResult} to an XML response</li>
 *   <li>Destroys the session on {@link EndScreen}</li>
 * </ol>
 *
 * Application developers never interact with this class directly.
 */
@ApplicationScoped
public class CardiskEngine {

    private static final Logger LOG = Logger.getLogger(CardiskEngine.class.getName());

    /** Registry: route path → bean + method */
    private final Map<String, RouteEntry> routes = new HashMap<>();

    @Inject
    SessionStore sessionStore;

    @Inject
    BeanManager beanManager;

    @PostConstruct
    void init() {
        for (Bean<?> bean : beanManager.getBeans(Object.class, Any.Literal.INSTANCE)) {
            Class<?> beanClass = bean.getBeanClass();
            if (beanClass.isAnnotationPresent(Cardisk.class)) {
                @SuppressWarnings("unchecked")
                Bean<Object> typedBean = (Bean<Object>) bean;
                CreationalContext<Object> ctx = beanManager.createCreationalContext(typedBean);
                Object instance = beanManager.getReference(typedBean, beanClass, ctx);
                registerScreens(instance, beanClass);
            }
        }

        if (routes.isEmpty()) {
            LOG.warning("[Cardisk] No @Cardisk classes found. Did you annotate your app class?");
        } else {
            LOG.info("[Cardisk] Registered routes: " + routes.keySet());
        }
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    public UssdResponse process(UssdRequest req) {
        if (req.msisdn == null || req.sessionId == null) {
            return UssdResponse.end("Invalid request.");
        }

        SessionData session = sessionStore.getOrCreate(req.sessionId, req.msisdn);

        if (req.type == 1) {
            session.currentRoute = "/";
            session.menuRoutes   = null;
            session.store.clear();
        }

        String route = resolveRoute(session, req.msg);
        session.currentRoute = route;

        CardiskContext ctx = CardiskContext.create(req.msisdn, req.sessionId, req.msg, session.store);
        UssdResult result  = invoke(route, ctx);

        return toResponse(result, session);
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private boolean hasCardiskAnnotation(Class<?> clazz) {
        Class<?> c = clazz;
        while (c != null && c != Object.class) {
            if (c.isAnnotationPresent(Cardisk.class)) return true;
            c = c.getSuperclass();
        }
        return false;
    }

    private Class<?> findCardiskClass(Class<?> clazz) {
        Class<?> c = clazz;
        while (c != null && c != Object.class) {
            if (c.isAnnotationPresent(Cardisk.class)) return c;
            c = c.getSuperclass();
        }
        return clazz;
    }

    private void registerScreens(Object bean, Class<?> clazz) {
        Class<?> target = findCardiskClass(clazz);
        for (Method method : target.getDeclaredMethods()) {
            Screen screen = method.getAnnotation(Screen.class);
            if (screen != null) {
                String path = screen.value();
                if (!path.startsWith("/")) {
                    throw new IllegalArgumentException(
                        "@Screen path must start with '/': " + path + " on " + target.getName());
                }
                method.setAccessible(true);
                routes.put(path, new RouteEntry(bean, method));
                LOG.info("[Cardisk] Registered: " + path
                    + " -> " + target.getSimpleName() + "#" + method.getName());
            }
        }
    }

    private String resolveRoute(SessionData session, String input) {
        if (input != null && !input.isBlank() && session.menuRoutes != null) {
            try {
                int idx = Integer.parseInt(input.trim()) - 1;
                if (idx >= 0 && idx < session.menuRoutes.size()) {
                    String chosen = session.menuRoutes.get(idx);
                    session.menuRoutes = null;
                    return chosen;
                }
            } catch (NumberFormatException ignored) {}
        }
        return session.currentRoute;
    }

    private UssdResult invoke(String route, CardiskContext ctx) {
        RouteEntry entry = routes.get(route);
        if (entry == null) {
            LOG.warning("[Cardisk] No handler for route: " + route);
            return EndScreen.of("Service unavailable.");
        }
        try {
            Method method    = entry.method();
            Class<?>[] params = method.getParameterTypes();
            Object result;

            if (params.length == 0) {
                result = method.invoke(entry.bean());
            } else if (params.length == 1 && params[0] == CardiskContext.class) {
                result = method.invoke(entry.bean(), ctx);
            } else {
                LOG.severe("[Cardisk] Invalid signature on " + method.getName()
                    + ". Use no params or a single CardiskContext param.");
                return EndScreen.of("Configuration error.");
            }

            if (result instanceof UssdResult r) return r;

            LOG.severe("[Cardisk] Handler " + method.getName()
                + " returned " + (result == null ? "null" : result.getClass().getName())
                + ". Must return Menu, InputScreen, or EndScreen.");
            return EndScreen.of("Configuration error.");

        } catch (Exception e) {
            LOG.log(Level.SEVERE, "[Cardisk] Error invoking handler for route: " + route, e);
            return EndScreen.of("An unexpected error occurred.");
        }
    }

    private UssdResponse toResponse(UssdResult result, SessionData session) {
        return switch (result) {
            case Menu menu -> {
                session.menuRoutes = menu.getOptions()
                    .stream()
                    .map(Menu.MenuOption::route)
                    .toList();
                yield UssdResponse.cont(menu.render());
            }
            case InputScreen input -> {
                session.currentRoute = input.getNextRoute();
                session.menuRoutes   = null;
                yield UssdResponse.cont(input.getPrompt());
            }
            case EndScreen end -> {
                sessionStore.remove(session.id);
                yield UssdResponse.end(end.getMessage());
            }
        };
    }

    private record RouteEntry(Object bean, Method method) {}
}
