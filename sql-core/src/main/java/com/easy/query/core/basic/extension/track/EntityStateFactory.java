package com.easy.query.core.basic.extension.track;

import com.easy.query.core.metadata.EntityMetadata;

public interface EntityStateFactory {
    EntityState create(EntityMetadata entityMetadata, String trackKey, Object originalValue, Object currentValue, boolean queryTracking);
}
