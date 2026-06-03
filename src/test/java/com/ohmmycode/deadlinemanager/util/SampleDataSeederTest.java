package com.ohmmycode.deadlinemanager.util;

import com.ohmmycode.deadlinemanager.TestSupport;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SampleDataSeederTest extends TestSupport {

    @Test
    void seedIfEmpty_insertsSampleDeadlines() {
        SampleDataSeeder seeder = new SampleDataSeeder(deadlineRepository, deadlineService, activityLogService);

        assertTrue(seeder.isDatabaseEmpty());
        int seeded = seeder.seedIfEmpty();

        assertEquals(20, seeded);
        assertEquals(20, deadlineRepository.countAll());
        assertFalse(seeder.isDatabaseEmpty());
    }

    @Test
    void seedIfEmpty_skipsWhenDataExists() {
        SampleDataSeeder seeder = new SampleDataSeeder(deadlineRepository, deadlineService, activityLogService);
        seeder.seedIfEmpty();

        int secondRun = seeder.seedIfEmpty();

        assertEquals(0, secondRun);
        assertEquals(20, deadlineRepository.countAll());
    }

    @Test
    void seedSampleData_alwaysAddsMore() {
        SampleDataSeeder seeder = new SampleDataSeeder(deadlineRepository, deadlineService, activityLogService);
        seeder.seedSampleData();

        int added = seeder.seedSampleData();

        assertEquals(20, added);
        assertEquals(40, deadlineRepository.countAll());
    }

    @Test
    void buildSampleDeadlines_coversAllCategories() {
        var samples = SampleDataSeeder.buildSampleDeadlines(java.time.LocalDate.now());

        assertEquals(20, samples.size());
        assertEquals(8, samples.stream().map(d -> d.getCategory()).distinct().count());
    }
}
