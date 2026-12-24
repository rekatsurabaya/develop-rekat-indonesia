package com.dure.imonitor.record;

import java.util.Set;

public record GlobalFilterRecord(boolean levelBased, Set<Long> existingFilteredUser) {
}