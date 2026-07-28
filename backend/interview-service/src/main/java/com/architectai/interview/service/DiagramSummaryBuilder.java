package com.architectai.interview.service;

import com.architectai.interview.dto.ConnectionSummary;
import com.architectai.interview.dto.ShapeSummary;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DiagramSummaryBuilder {

    public String build(List<ShapeSummary> shapes, List<ConnectionSummary> connections) {
        if ((shapes == null || shapes.isEmpty()) && (connections == null || connections.isEmpty())) {
            return "(nothing drawn yet)";
        }

        StringBuilder sb = new StringBuilder();
        if (shapes != null && !shapes.isEmpty()) {
            sb.append("Shapes: ");
            sb.append(shapes.stream()
                    .map(s -> "%s (%s)".formatted(
                            s.label() == null || s.label().isBlank() ? "unlabeled" : s.label(),
                            s.type() == null ? "shape" : s.type()))
                    .reduce((a, b) -> a + ", " + b)
                    .orElse(""));
        }
        if (connections != null && !connections.isEmpty()) {
            if (!sb.isEmpty()) {
                sb.append("\n");
            }
            sb.append("Connections: ");
            sb.append(connections.stream()
                    .map(c -> "%s -> %s".formatted(c.fromLabel(), c.toLabel()))
                    .reduce((a, b) -> a + ", " + b)
                    .orElse(""));
        }
        return sb.toString();
    }
}
