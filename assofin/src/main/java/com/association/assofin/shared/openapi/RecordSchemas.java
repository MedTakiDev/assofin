package com.association.assofin.shared.openapi;

import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverterContext;
import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.models.media.Schema;
import org.jspecify.annotations.Nullable;

/** Helpers for model converters that refine the schema of a record (FE-05). */
public final class RecordSchemas {

    private RecordSchemas() {}

    /** The record class behind a type being resolved; null when it isn't a record. */
    public static @Nullable Class<?> recordClass(AnnotatedType type) {
        Class<?> raw = Json.mapper().constructType(type.getType()).getRawClass();
        return raw != null && raw.isRecord() ? raw : null;
    }

    /**
     * The model a resolution produced: springdoc often returns a {@code $ref} to it and keeps the
     * model itself among the defined ones. Null when it has no properties to refine.
     */
    public static @Nullable Schema<?> definition(@Nullable Schema<?> resolved, ModelConverterContext context) {
        if (resolved == null) {
            return null;
        }
        String ref = resolved.get$ref();
        Schema<?> model =
                ref == null ? resolved : context.getDefinedModels().get(ref.substring(ref.lastIndexOf('/') + 1));
        return model != null && model.getProperties() != null ? model : null;
    }
}
