package org.dromara.yy.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.ibatis.session.Configuration;
import org.dromara.yy.domain.YyOrder;
import org.dromara.yy.domain.bo.YyOrderBo;
import org.dromara.yy.mapper.YyOrderMapper;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class YyOrderServiceImplTest {

    @Mock
    private YyOrderMapper orderMapper;

    @InjectMocks
    private YyOrderServiceImpl service;

    @Tag("dev")
    @Test
    void queryListShouldBuildKeywordAndTimeFilters() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new Configuration(), "test"), YyOrder.class);

        YyOrderBo bo = new YyOrderBo();
        bo.setKeyword("138");
        bo.setBeginOrderTime(new java.util.Date(1748707200000L));
        bo.setEndArrivalTime(new java.util.Date(1748880000000L));

        when(orderMapper.selectVoList(any())).thenReturn(List.of());

        service.queryList(bo);

        ArgumentCaptor<Wrapper<YyOrder>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(orderMapper).selectVoList(captor.capture());
        String sqlSegment = captor.getValue().getSqlSegment();

        assertContainsAny(sqlSegment, "order_no", "orderNo");
        assertContainsAny(sqlSegment, "customer_name", "customerName");
        assertContainsAny(sqlSegment, "customer_phone", "customerPhone");
        assertContainsAny(sqlSegment, "external_order_id", "externalOrderId");
        assertContainsAny(sqlSegment, "order_time", "orderTime");
        assertContainsAny(sqlSegment, "arrival_time", "arrivalTime");
    }

    private static void assertContainsAny(String actual, String... expectedItems) {
        for (String expected : expectedItems) {
            if (actual.contains(expected)) {
                return;
            }
        }
        assertTrue(false, () -> "SQL segment should contain one of " + List.of(expectedItems) + ", actual: " + actual);
    }
}
