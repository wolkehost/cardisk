package io.wolke.cardisk.engine;

import io.micrometer.core.instrument.MeterRegistry;
import io.wolke.cardisk.session.SessionStore;
import io.wolke.cardisk.xml.UssdRequest;
import io.wolke.cardisk.xml.UssdResponse;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.concurrent.TimeUnit;

/**
 * The single HTTP entry point for all USSD requests.
 *
 * <p>Part of the framework — application developers do NOT create any
 * JAX-RS resource. Annotate your class with {@link io.wolke.cardisk.annotation.Cardisk}
 * and the framework does the rest.
 *
 * <p>Endpoint: {@code POST /ussd}
 * <br>Content-Type: {@code application/xml}
 */
@Path("/ussd")
@Produces(MediaType.APPLICATION_XML)
@Consumes(MediaType.APPLICATION_XML)
public class CardiskEntrypoint {

    @Inject CardiskEngine engine;
    @Inject SessionStore  sessionStore;
    @Inject MeterRegistry meterRegistry;

    @POST
    public UssdResponse handle(UssdRequest request) {
        meterRegistry.counter("cardisk.requests.total",
            "type", request.type == 1 ? "new" : "continue").increment();

        long start    = System.currentTimeMillis();
        UssdResponse response = engine.process(request);
        long duration = System.currentTimeMillis() - start;

        meterRegistry.timer("cardisk.request.duration")
            .record(duration, TimeUnit.MILLISECONDS);
        meterRegistry.gauge("cardisk.sessions.active",
            sessionStore, SessionStore::size);

        return response;
    }
}
