package kr.ac.knue.cms.common.api;

import java.util.List;

public record PagedResult<T>(List<T> items, PageMeta page) {
}
