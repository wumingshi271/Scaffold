package com.personal.scaffold.modules.dto;

import java.util.List;
import java.util.function.Function;

public record PageResult<T>(List<T> records, long total, long size, long current, long pages) {
    public <R> PageResult<R> map(Function<T, R> mapper) {
        return new PageResult<>(records.stream().map(mapper).toList(), total, size, current, pages);
    }
}
