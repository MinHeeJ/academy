package kr.ac.knue.evaluation.common.api;

import java.util.List;

public record GenericList<T>(List<T> items, int page, int total) {
}
