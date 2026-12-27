package com.association.assofin.permission;

import com.association.assofin.shared.openapi.RecordSchemas;
import com.association.assofin.shared.security.permission.PermissionValues;
import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverter;
import io.swagger.v3.core.converter.ModelConverterContext;
import io.swagger.v3.oas.models.media.Schema;
import java.lang.reflect.RecordComponent;
import java.util.Iterator;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

/**
 * Types every {@link PermissionValues} component as a list of {@code Permission} in the contract
 * (FE-05). springdoc picks up every {@link ModelConverter} bean.
 */
@Component
class PermissionValuesModelConverter implements ModelConverter {

    @Override
    public @Nullable Schema<?> resolve(
            AnnotatedType type, ModelConverterContext context, Iterator<ModelConverter> chain) {
        Schema<?> resolved = chain.hasNext() ? chain.next().resolve(type, context, chain) : null;
        Class<?> record = RecordSchemas.recordClass(type);
        Schema<?> model = record == null ? null : RecordSchemas.definition(resolved, context);
        if (model == null) {
            return resolved;
        }
        for (RecordComponent component : record.getRecordComponents()) {
            if (!component.isAnnotationPresent(PermissionValues.class)) {
                continue;
            }
            Schema<?> property = model.getProperties().get(component.getName());
            if (property == null || property.getItems() == null) {
                throw new IllegalStateException("@PermissionValues on " + record.getSimpleName() + "."
                        + component.getName() + ": only a collection of permission values can carry it");
            }
            property.setItems(new Schema<>().$ref(PermissionOpenApi.REF));
        }
        return resolved;
    }
}
