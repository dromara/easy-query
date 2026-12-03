package com.easy.query.core.basic.extension.track;

import com.easy.query.core.metadata.ColumnMetadata;
import com.easy.query.core.metadata.EntityMetadata;
import com.easy.query.core.metadata.NavigateMetadata;
import com.easy.query.core.util.EasyBeanUtil;
import com.easy.query.core.util.EasyTrackUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public abstract class AbstractEntityState implements EntityState {
    protected final EntityMetadata entityMetadata;
    protected Object originalValue;
    protected final Object currentValue;
    protected final String trackKey;

    private List<NavigateMetadata> includes;
    private Map<NavigateMetadata, Set<String>> includeWithTrackKeyMap;

    public AbstractEntityState(EntityMetadata entityMetadata, String trackKey, Object originalValue, Object currentValue) {
        this.trackKey = trackKey;
        assert entityMetadata != null;
        assert originalValue != null;
        assert currentValue != null;
        this.entityMetadata = entityMetadata;
        this.originalValue = originalValue;
        this.currentValue = currentValue;
    }

    @Override
    public Class<?> getEntityClass() {
        return entityMetadata.getEntityClass();
    }

    @Override
    public EntityMetadata getEntityMetadata() {
        return entityMetadata;
    }

    @Override
    public String getTrackKey() {
        return trackKey;
    }

    @Override
    public Object getOriginalValue() {
        return originalValue;
    }

    @Override
    public Object getCurrentValue() {
        return currentValue;
    }

    @Override
    public List<NavigateMetadata> getIncludes() {
        return includes;
    }

    @Override
    public void setAppendIncludes(List<NavigateMetadata> includes) {
        if (this.includes != null) {
            if (includes != null) {
                for (NavigateMetadata include : includes) {
                    addInclude(include);
                }
            }
        } else {
            this.includes = includes;
        }
    }

    @Override
    public boolean addInclude(NavigateMetadata navigateMetadata) {
        if (includes == null) {
            includes = new ArrayList<>();
        }
        if (!includes.contains(navigateMetadata)) {
            includes.add(navigateMetadata);
            return true;
        }
        return false;
    }

    @Override
    public void addTrackKey(NavigateMetadata navigateMetadata, String trackKey) {
        if (includeWithTrackKeyMap == null) {
            includeWithTrackKeyMap = new HashMap<>();
        }
        Set<String> trackKeys = includeWithTrackKeyMap.computeIfAbsent(navigateMetadata, o -> new LinkedHashSet<>());
        if (trackKey != null) {
            trackKeys.add(trackKey);
        }
    }

    @Override
    public Set<String> getTrackKeys(NavigateMetadata navigateMetadata) {
        if (includeWithTrackKeyMap == null) {
            return null;
        }
        return includeWithTrackKeyMap.get(navigateMetadata);
    }

    @Override
    public Set<String> getTrackKeys(NavigateMetadata navigateMetadata, Set<String> defaultValue) {
        Set<String> trackKeys = getTrackKeys(navigateMetadata);
        if (trackKeys == null) {
            return defaultValue;
        }
        return trackKeys;
    }

    @Override
    public EntityValueState getEntityValueState(String propertyName) {
        ColumnMetadata columnMetadata = entityMetadata.getColumnNotNull(propertyName);
        return getEntityValueState(columnMetadata);
    }

    @Override
    public EntityValueState getEntityValueState(ColumnMetadata columnMetadata) {
        Object originalPropertyValue = EasyBeanUtil.getPropertyValue(originalValue, entityMetadata, columnMetadata);
        Object currentPropertyValue = EasyBeanUtil.getPropertyValue(currentValue, entityMetadata, columnMetadata);
        return new EntityValueState(columnMetadata, originalPropertyValue, currentPropertyValue);
    }

    @Override
    public void refresh() {
        this.originalValue = EasyTrackUtil.createAndCopyValue(currentValue, entityMetadata);
    }
}
