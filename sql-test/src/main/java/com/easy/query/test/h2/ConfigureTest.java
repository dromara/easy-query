package com.easy.query.test.h2;

import com.easy.query.api.proxy.client.DefaultEasyEntityQuery;
import com.easy.query.api.proxy.client.EasyEntityQuery;
import com.easy.query.core.annotation.Configure;
import com.easy.query.core.basic.api.select.Query;
import com.easy.query.core.bootstrapper.EasyQueryBootstrapper;
import com.easy.query.core.enums.EasyBehaviorEnum;
import com.easy.query.core.proxy.sql.Select;
import com.easy.query.h2.config.H2DatabaseConfiguration;
import com.easy.query.test.common.EmptyDataSource;
import com.easy.query.test.h2.domain.TbOrder;
import lombok.Data;
import org.junit.Assert;
import org.junit.Test;

public class ConfigureTest {
    private static final EasyEntityQuery easyEntityQuery = new DefaultEasyEntityQuery(EasyQueryBootstrapper.defaultBuilderConfiguration()
            .setDefaultDataSource(new EmptyDataSource())
            .useDatabaseConfigure(new H2DatabaseConfiguration())
            .build());

    static {
        easyEntityQuery.getRuntimeContext().getQueryConfiguration()
                .applyNavigateExtraFilterStrategy(new TbOrder.NameXMTbAccountExtraFilter());
    }

    @Test
    public void testSelectConfigure() {
        Query<ConfiguredDTO> query = easyEntityQuery.queryable(TbOrder.class)
                .select(ConfiguredDTO.class);

        assertConfigureApplied(query);
    }

    @Test
    public void testSelectProxyConfigure() {
        Query<ConfiguredDTO> query = easyEntityQuery.queryable(TbOrder.class)
                .select(o -> Select.of(ConfiguredDTO.class, o.id().as("id")));

        assertConfigureApplied(query);
    }

    @Test
    public void testSelectAutoIncludeConfigure() {
        Query<ConfiguredDTO> query = easyEntityQuery.queryable(TbOrder.class)
                .selectAutoInclude(ConfiguredDTO.class);

        assertConfigureApplied(query);
    }

    @Test
    public void testSelectWithoutConfigure() {
        Query<UnconfiguredDTO> query = easyEntityQuery.queryable(TbOrder.class)
                .select(UnconfiguredDTO.class);

        Assert.assertFalse(hasSmartPredicate(query));
        Assert.assertFalse(query.toSQL().isEmpty());
    }

    private static void assertConfigureApplied(Query<?> query) {
        Assert.assertTrue(hasSmartPredicate(query));
        Assert.assertFalse(query.toSQL().isEmpty());
    }

    private static boolean hasSmartPredicate(Query<?> query) {
        return query.getSQLEntityExpressionBuilder().getExpressionContext().getBehavior().hasBehavior(EasyBehaviorEnum.SMART_PREDICATE);
    }

    @Data
    @Configure(EasyBehaviorEnum.SMART_PREDICATE)
    public static class ConfiguredDTO {
        private String id;
    }

    @Data
    public static class UnconfiguredDTO {
        private String id;
    }
}
