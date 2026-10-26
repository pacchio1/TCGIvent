package org.tcgivent.dto;

import jakarta.validation.constraints.Size;
import java.util.List;

public record GameIdsRequest(@Size(max = 100) List<Long> gameIds) {
}
