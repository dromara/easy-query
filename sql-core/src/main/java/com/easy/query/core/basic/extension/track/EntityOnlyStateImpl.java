package com.easy.query.core.basic.extension.track;

import com.easy.query.core.metadata.EntityMetadata;

import java.util.Collection;

public class EntityOnlyStateImpl extends AbstractEntityState {

    public EntityOnlyStateImpl(EntityMetadata entityMetadata, String trackKey, Object originalValue, Object currentValue, boolean queryTracking) {
        super(entityMetadata, trackKey, originalValue, currentValue);
    }

    @Override
    public void mergeQueryColumns(Object queryEntity, Collection<String> queryColumns) {
    }

    @Override
    public boolean isColumnLoaded(String propertyName) {
        return true;
    }

    @Override
    public void markModified(String propertyName) {
    }
}
