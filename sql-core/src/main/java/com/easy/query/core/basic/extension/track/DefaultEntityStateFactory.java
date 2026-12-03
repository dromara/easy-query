package com.easy.query.core.basic.extension.track;

import com.easy.query.core.configuration.EasyQueryOption;
import com.easy.query.core.enums.TrackModeEnum;
import com.easy.query.core.metadata.EntityMetadata;

public class DefaultEntityStateFactory implements EntityStateFactory {
    private final EasyQueryOption easyQueryOption;

    public DefaultEntityStateFactory(EasyQueryOption easyQueryOption) {
        this.easyQueryOption = easyQueryOption;
    }

    @Override
    public EntityState create(EntityMetadata entityMetadata, String trackKey, Object originalValue, Object currentValue, boolean queryTracking) {
        if (easyQueryOption.getTrackMode() == TrackModeEnum.ENTITY_COLUMNS) {
            return new EntityColumnsStateImpl(entityMetadata, trackKey, originalValue, currentValue, queryTracking);
        }
        return new EntityOnlyStateImpl(entityMetadata, trackKey, originalValue, currentValue, queryTracking);
    }
}
