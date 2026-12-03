package com.easy.query.core.basic.extension.track;

import com.easy.query.core.metadata.ColumnMetadata;
import com.easy.query.core.util.EasyObjectUtil;

import java.util.Objects;

/**
 * @author xuejiaming
 * 只表示当时那一刻的数据状态
 * create time 2023/3/18 21:22
 */
public class EntityValueState {
    private final ColumnMetadata columnMetadata;
    private final Object original;
    private final Object current;
    private final boolean loaded;
    private final boolean explicitlyModified;
    private Boolean isChange;

    public EntityValueState(ColumnMetadata columnMetadata, Object original, Object current) {
        this(columnMetadata, original, current, true, false);
    }

    public EntityValueState(ColumnMetadata columnMetadata, Object original, Object current, boolean loaded, boolean explicitlyModified) {
        this.columnMetadata = columnMetadata;
        this.original = original;
        this.current = current;
        this.loaded = loaded;
        this.explicitlyModified = explicitlyModified;
    }

    public String getProperty() {
        return columnMetadata.getPropertyName();
    }

    public ColumnMetadata getColumnMetadata() {
        return columnMetadata;
    }

    public Object getOriginal() {
        return original;
    }

    public Object getCurrent() {
        return current;
    }

    public boolean isChanged() {
        return !notChanged();
    }

    public boolean notChanged() {
        if (isChange != null) {
            return !isChange;
        }
        boolean nc = notChanged0();
        this.isChange = !nc;
        return nc;
    }

    private boolean notChanged0() {
        if (explicitlyModified) {
            return false;
        }
        if (!loaded) {
            return true;
        }
        if (original == null && current == null) {
            return true;
        }
        if (original == null) {
            return false;
        }
        if (current == null) {
            return false;
        }
        if (Comparable.class.isAssignableFrom(columnMetadata.getPropertyType())) {
            return ((Comparable<?>) original).compareTo(EasyObjectUtil.typeCastNotNull(current)) == 0;
        }
        return Objects.equals(original, current);
    }
}
