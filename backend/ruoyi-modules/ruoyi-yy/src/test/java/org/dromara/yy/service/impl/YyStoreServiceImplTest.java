package org.dromara.yy.service.impl;

import org.dromara.yy.domain.YyStore;
import org.dromara.yy.domain.bo.YyStoreBo;
import org.dromara.yy.mapper.YyStoreMapper;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class YyStoreServiceImplTest {

    @Mock
    private YyStoreMapper storeMapper;

    @InjectMocks
    private YyStoreServiceImpl service;

    @Tag("dev")
    @Test
    void insertByBoShouldPersistStoreAndBackfillId() {
        YyStoreBo bo = new YyStoreBo();
        bo.setStoreCode("HQ-001");
        bo.setStoreName("旗舰店");
        bo.setStatus("0");

        when(storeMapper.insert(any(YyStore.class))).thenAnswer(invocation -> {
            YyStore entity = invocation.getArgument(0);
            entity.setId(620100L);
            return 1;
        });

        assertTrue(service.insertByBo(bo));
        assertEquals(620100L, bo.getId());

        ArgumentCaptor<YyStore> captor = ArgumentCaptor.forClass(YyStore.class);
        verify(storeMapper).insert(captor.capture());
        YyStore saved = captor.getValue();
        assertEquals("HQ-001", saved.getStoreCode());
        assertEquals("旗舰店", saved.getStoreName());
        assertEquals("0", saved.getStatus());
    }
}
