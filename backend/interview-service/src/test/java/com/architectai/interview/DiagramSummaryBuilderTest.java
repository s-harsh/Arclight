package com.architectai.interview;

import com.architectai.interview.dto.ConnectionSummary;
import com.architectai.interview.dto.ShapeSummary;
import com.architectai.interview.service.DiagramSummaryBuilder;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DiagramSummaryBuilderTest {

    private final DiagramSummaryBuilder builder = new DiagramSummaryBuilder();

    @Test
    void returnsPlaceholderWhenNothingDrawn() {
        assertThat(builder.build(List.of(), List.of())).isEqualTo("(nothing drawn yet)");
        assertThat(builder.build(null, null)).isEqualTo("(nothing drawn yet)");
    }

    @Test
    void summarizesShapesAndConnections() {
        List<ShapeSummary> shapes = List.of(
                new ShapeSummary("1", "rectangle", "API Gateway"),
                new ShapeSummary("2", "ellipse", "Redis Cache")
        );
        List<ConnectionSummary> connections = List.of(new ConnectionSummary("API Gateway", "Redis Cache"));

        String summary = builder.build(shapes, connections);

        assertThat(summary).contains("API Gateway (rectangle)");
        assertThat(summary).contains("Redis Cache (ellipse)");
        assertThat(summary).contains("API Gateway -> Redis Cache");
    }
}
