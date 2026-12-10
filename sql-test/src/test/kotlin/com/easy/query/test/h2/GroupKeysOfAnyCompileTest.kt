package com.easy.query.test.h2

import com.easy.query.api.proxy.client.EasyEntityQuery
import com.easy.query.core.proxy.PropTypeColumn
import com.easy.query.core.proxy.core.draft.Draft3
import com.easy.query.core.proxy.sql.GroupKeys
import com.easy.query.core.proxy.sql.Select
import com.easy.query.test.h2.domain.ALLTYPE

class GroupKeysOfAnyCompileTest {
    fun highDimensionGroupBy(easyEntityQuery: EasyEntityQuery): List<Draft3<String, Int, Long>> {
        return easyEntityQuery.queryable(ALLTYPE::class.java)
            .groupBy { t ->
                val keys = arrayOf<PropTypeColumn<*>>(
                    t.id(),
                    t.numberDecimal(),
                    t.numberFloat(),
                    t.numberDouble(),
                    t.numberShort(),
                    t.numberInteger(),
                    t.numberLong(),
                    t.numberByte(),
                    t.timeLocalDateTime(),
                    t.timeLocalDate(),
                    t.timeLocalTime(),
                    t.onlyDate(),
                    t.sqlDate(),
                    t.onlyTime(),
                    t.enable(),
                    t.value().concat("_group")
                )
                GroupKeys.ofAny(*keys)
            }
            .select { group ->
                Select.DRAFT.of(
                    group.keyAt<String>(0),
                    group.keyAt<Int>(5),
                    group.count()
                )
            }
            .toList()
    }
}
