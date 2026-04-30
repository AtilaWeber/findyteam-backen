package com.findyteam.rest.dto;

import java.util.List;

public class PagedResponse<T> {
    public List<T> items;
    public long total;
    public int page;
    public int size;
}