package org.dromara.yy.service;

import org.dromara.yy.service.impl.YyMetaServiceImpl;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class YyMetaServiceImplTest {

    @Tag("dev")
    @Test
    void shouldExposeSevenPriorityFeatures() {
        YyMetaServiceImpl service = new YyMetaServiceImpl();
        List<String> codes = service.listPriorityFeatures().stream()
            .map(feature -> feature.getCode())
            .toList();

        assertEquals(List.of("B-029", "B-002", "B-008", "B-022", "C-020", "B-026", "B-027"), codes);
    }
}
