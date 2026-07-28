package com.architectai.interview.dto;

import java.util.List;

public record SnapshotRequest(
        Object excalidrawElements,
        List<ShapeSummary> shapes,
        List<ConnectionSummary> connections,
        String note
) {
}
