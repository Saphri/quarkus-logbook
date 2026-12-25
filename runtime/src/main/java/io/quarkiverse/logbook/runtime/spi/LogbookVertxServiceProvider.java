package io.quarkiverse.logbook.runtime.spi;

import org.zalando.logbook.Logbook.ResponseProcessingStage;

import io.vertx.core.internal.VertxBootstrap;
import io.vertx.core.spi.VertxServiceProvider;
import io.vertx.core.spi.context.storage.ContextLocal;

/**
 * Registers the Logbook response-processing stage as a Vert.x context local before Vert.x instances are created.
 */
public final class LogbookVertxServiceProvider implements VertxServiceProvider {

    static final ContextLocal<ResponseProcessingStage> LOGBOOK_STAGE = ContextLocal
            .registerLocal(ResponseProcessingStage.class);

    @Override
    public void init(VertxBootstrap builder) {
        // The context local is registered during provider discovery; no Vert.x builder configuration is needed.
    }
}
