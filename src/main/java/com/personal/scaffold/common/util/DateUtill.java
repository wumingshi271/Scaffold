package com.personal.scaffold.common.util;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;

import java.text.SimpleDateFormat;
import java.util.Date;

public class DateUtill {
    public String format(Date date){
        return DateUtil.format(date, DatePattern.NORM_DATETIME_FORMAT);
    }
}
