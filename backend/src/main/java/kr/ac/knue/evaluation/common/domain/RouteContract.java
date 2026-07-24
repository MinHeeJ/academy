package kr.ac.knue.evaluation.common.domain;

import java.util.List;

public record RouteContract(String canonicalId, String sourceId, String title, String route, String apiPath, String operationId, String entityName, String menuGroup, List<String> searchFields, List<String> columns) { }
