package com.association.assofin.shared.openapi;

import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverter;
import io.swagger.v3.core.converter.ModelConverterContext;
import io.swagger.v3.oas.models.media.Schema;
import java.lang.reflect.RecordComponent;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

/**
 * Makes the OpenAPI schemas of records say what the code says (FE-05): a component is
 * <b>required</b> unless it is annotated {@code @Nullable}, and a {@code @Nullable} one may be
 * {@code null}. Without this, springdoc marks no response field as required, so generated
 * TypeScript types would make every field optional, and none nullable.
 *
 * <p>Only records: every DTO of the API is one. springdoc picks up every {@link ModelConverter}
 * bean.
 */
@Component
public class RecordNullabilityModelConverter implements ModelConverter {

    private static final String REF_PREFIX = "#/components/schemas/";

    @Override
    public @Nullable Schema<?> resolve(
            AnnotatedType type, ModelConverterContext context, Iterator<ModelConverter> chain) {
        Schema<?> resolved = chain.hasNext() ? chain.next().resolve(type, context, chain) : null;
        if (resolved == null) {
            return null;
        }
        Class<?> record = RecordSchemas.recordClass(type);
        Schema<?> model = record == null ? null : RecordSchemas.definition(resolved, context);
        if (model != null) {
            describe(record, model);
        }
        return resolved;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void describe(Class<?> record, Schema<?> model) {
        Map<String, Schema> properties = model.getProperties();
        List<String> required = model.getRequired();
        for (RecordComponent component : record.getRecordComponents()) {
            Schema property = properties.get(component.getName());
            if (property == null) {
                continue;
            }
            if (component.getAnnotatedType().isAnnotationPresent(Nullable.class)) {
                allowNull(property);
            } else if (required == null || !required.contains(component.getName())) {
                model.addRequiredItem(component.getName());
                required = model.getRequired();
            }
        }
    }

    /** OpenAPI 3.1: {@code type: [string, null]}. A $ref can't carry a type, so it gets anyOf. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void allowNull(Schema property) {
        Set<String> types = property.getTypes();
        if (types != null && !types.isEmpty()) {
            property.addType("null");
        } else if (property.get$ref() != null && property.get$ref().startsWith(REF_PREFIX)) {
            Schema reference = new Schema().$ref(property.get$ref());
            property.set$ref(null);
            property.setAnyOf(List.of(reference, new Schema().addType("null")));
        }
    }
}
