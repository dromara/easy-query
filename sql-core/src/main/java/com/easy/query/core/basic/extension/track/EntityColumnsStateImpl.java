package com.easy.query.core.basic.extension.track;

import com.easy.query.core.metadata.ColumnMetadata;
import com.easy.query.core.metadata.EntityMetadata;
import com.easy.query.core.util.EasyBeanUtil;
import com.easy.query.core.util.EasyTrackUtil;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class EntityColumnsStateImpl extends AbstractEntityState {
    private Set<String> loadedColumns;
    private Set<String> modifiedColumns;

    public EntityColumnsStateImpl(EntityMetadata entityMetadata, String trackKey, Object originalValue, Object currentValue, boolean queryTracking) {
        super(entityMetadata, trackKey, originalValue, currentValue);
        this.loadedColumns = queryTracking ? new HashSet<>() : null;
    }

    @Override
    public void mergeQueryColumns(Object queryEntity, Collection<String> queryColumns) {
        if (loadedColumns == null || queryColumns.isEmpty() || loadedColumns.containsAll(queryColumns)) {
            return;
        }
        Object queryOriginal = null;
        for (String propertyName : queryColumns) {
            if (loadedColumns.contains(propertyName)) {
                continue;
            }
            ColumnMetadata columnMetadata = entityMetadata.getColumnNotNull(propertyName);
            if (queryOriginal == null) {
                queryOriginal = EasyTrackUtil.createAndCopyValue(queryEntity, entityMetadata);
            }
            Object originalPropertyValue = EasyBeanUtil.getPropertyValue(queryOriginal, entityMetadata, columnMetadata);
            EasyBeanUtil.setPropertyValue(originalValue, columnMetadata, originalPropertyValue);
            if (modifiedColumns == null || !modifiedColumns.contains(propertyName)) {
                Object currentPropertyValue = EasyBeanUtil.getPropertyValue(queryEntity, entityMetadata, columnMetadata);
                EasyBeanUtil.setPropertyValue(currentValue, columnMetadata, currentPropertyValue);
            }
            loadedColumns.add(propertyName);
        }
    }

    @Override
    public boolean isColumnLoaded(String propertyName) {
        return loadedColumns == null || loadedColumns.contains(propertyName);
    }

    @Override
    public void markModified(String propertyName) {
        if (modifiedColumns == null) {
            modifiedColumns = new HashSet<>();
        }
        modifiedColumns.add(propertyName);
    }

    @Override
    public EntityValueState getEntityValueState(ColumnMetadata columnMetadata) {
        Object originalPropertyValue = EasyBeanUtil.getPropertyValue(originalValue, entityMetadata, columnMetadata);
        Object currentPropertyValue = EasyBeanUtil.getPropertyValue(currentValue, entityMetadata, columnMetadata);
        String propertyName = columnMetadata.getPropertyName();
        boolean explicitlyModified = modifiedColumns != null && modifiedColumns.contains(propertyName);
        return new EntityValueState(columnMetadata, originalPropertyValue, currentPropertyValue, isColumnLoaded(propertyName), explicitlyModified);
    }

    @Override
    public void refresh() {
        super.refresh();
        if (loadedColumns != null && modifiedColumns != null) {
            loadedColumns.addAll(modifiedColumns);
        }
        if (modifiedColumns != null) {
            modifiedColumns.clear();
        }
    }
}
