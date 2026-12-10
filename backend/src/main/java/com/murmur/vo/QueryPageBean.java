package com.murmur.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QueryPageBean {

    private Integer pageSize;
    private Integer currentPage;
    private Integer total;
    private String title;

}
