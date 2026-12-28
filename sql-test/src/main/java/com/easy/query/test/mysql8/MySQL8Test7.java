package com.easy.query.test.mysql8;

import com.easy.query.core.basic.extension.listener.JdbcExecuteAfterArg;
import com.easy.query.core.basic.extension.track.EntityState;
import com.easy.query.core.basic.extension.track.TrackManager;
import com.easy.query.core.util.EasySQLUtil;
import com.easy.query.test.listener.ListenerContext;
import com.easy.query.test.mysql8.entity.M8Diff;
import org.junit.Assert;
import org.junit.Test;

public class MySQL8Test7 extends BaseEntityColumnsTest {
    @Test
    public void testInsertAndDiffUpdate() {
        String id = "m8-diff-test";
        easyEntityQuery.deletable(M8Diff.class).whereById(id).executeRows();
        TrackManager trackManager = easyEntityQuery.getRuntimeContext().getTrackManager();
        try {
            try {
                trackManager.begin();

                M8Diff m8Diff = new M8Diff();
                m8Diff.setId(id);
                m8Diff.setName("before");
                m8Diff.setAge(1);
                long insertRows = easyEntityQuery.insertable(m8Diff).executeRows();
                Assert.assertEquals(1, insertRows);
                EntityState entityState = easyEntityQuery.getTrackEntityStateNotNull(m8Diff);
                Assert.assertTrue(entityState.isColumnLoaded("name"));
                Assert.assertTrue(entityState.isColumnLoaded("age"));

                m8Diff.setName("after");
                m8Diff.setAge(1);

                ListenerContext listenerContext = new ListenerContext();
                listenerContextManager.startListen(listenerContext);
                long updateRows;
                try {
                    updateRows = easyEntityQuery.updatable(m8Diff).executeRows();
                } finally {
                    listenerContextManager.clear();
                }
                Assert.assertEquals(1, updateRows);

                JdbcExecuteAfterArg jdbcExecuteAfterArg = listenerContext.getJdbcExecuteAfterArg();
                Assert.assertNotNull(jdbcExecuteAfterArg);
                Assert.assertEquals("UPDATE `m8_diff` SET `name` = ? WHERE `id` = ?", jdbcExecuteAfterArg.getBeforeArg().getSql());
                Assert.assertEquals("after(String),m8-diff-test(String)", EasySQLUtil.sqlParameterToString(jdbcExecuteAfterArg.getBeforeArg().getSqlParameters().get(0)));
            } finally {
                trackManager.release();
            }
            Assert.assertFalse(trackManager.currentThreadTracking());

            M8Diff updated = easyEntityQuery.queryable(M8Diff.class).whereById(id).firstOrNull();
            Assert.assertNotNull(updated);
            Assert.assertEquals("after", updated.getName());
            Assert.assertEquals(Integer.valueOf(1), updated.getAge());
        } finally {
            easyEntityQuery.deletable(M8Diff.class).whereById(id).executeRows();
        }
    }
}
