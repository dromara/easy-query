package com.easy.query.core.proxy.grouping.proxy;

import com.easy.query.core.expression.builder.GroupSelector;
import com.easy.query.core.proxy.PropTypeColumn;
import com.easy.query.core.util.EasyObjectUtil;

import java.util.List;

public class GroupingAnyProxy<TSourceProxy> extends AbstractGroupingProxy<GroupingAnyProxy<TSourceProxy>, Object, TSourceProxy> {
    private final List<PropTypeColumn<?>> keys;

    public GroupingAnyProxy(List<PropTypeColumn<?>> keys, TSourceProxy tSourceProxy) {
        super(tSourceProxy);
        this.keys = keys;
    }

    @Override
    public Class<Object> getEntityClass() {
        return Object.class;
    }

    @Override
    public List<PropTypeColumn<?>> getKeys() {
        return keys;
    }

    public <T> PropTypeColumn<T> keyAt(int index) {
        return EasyObjectUtil.typeCastNullable(keys.get(index));
    }

    @Override
    public void accept(GroupSelector s) {
        for (PropTypeColumn<?> key : keys) {
            acceptGroupSelector(key, s);
        }
    }
}
