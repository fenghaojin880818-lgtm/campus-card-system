package com.sau.campuscard.service;

import com.sau.campuscard.model.ChartRow;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/** 图表数据加工：补齐无数据日期、计算柱状图百分比（纯 CSS 图表，无外部 CDN）。 */
public class AnalyticsService {
    public List<ChartRow> fillDaily(List<ChartRow> rows, LocalDate start, LocalDate end) {
        Map<String, ChartRow> byDay = new HashMap<>();
        for (ChartRow r : rows) byDay.put(String.valueOf(r.getLabel()).substring(0, 10), r);
        List<ChartRow> filled = new ArrayList<>();
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            ChartRow r = byDay.get(d.toString());
            if (r == null) {
                r = new ChartRow(); r.setLabel(d.toString());
                r.setAmount(BigDecimal.ZERO); r.setAmount2(BigDecimal.ZERO); r.setCount(0L);
            } else {
                r.setLabel(d.toString());
            }
            filled.add(r);
        }
        applyPercent(filled);
        // 充值与消费共用同一纵轴比例，避免两组柱子高度不可比
        BigDecimal max = BigDecimal.ZERO;
        for (ChartRow r : filled) {
            if (r.getAmount().compareTo(max) > 0) max = r.getAmount();
            if (r.getAmount2().compareTo(max) > 0) max = r.getAmount2();
        }
        for (ChartRow r : filled) {
            r.setPercent(max.signum() == 0 ? 0 : (int) Math.round(r.getAmount().doubleValue() * 100.0 / max.doubleValue()));
            r.setPercent2(max.signum() == 0 ? 0 : (int) Math.round(r.getAmount2().doubleValue() * 100.0 / max.doubleValue()));
        }
        return filled;
    }
    /** percent=amount 相对最大值，percent2=amount2 相对最大值；无 amount2 时用 count。 */
    public List<ChartRow> applyPercent(List<ChartRow> rows) {
        BigDecimal max1 = BigDecimal.ZERO, max2 = BigDecimal.ZERO;
        long maxCount = 0;
        for (ChartRow r : rows) {
            if (r.getAmount() != null && r.getAmount().compareTo(max1) > 0) max1 = r.getAmount();
            if (r.getAmount2() != null && r.getAmount2().compareTo(max2) > 0) max2 = r.getAmount2();
            if (r.getCount() != null && r.getCount() > maxCount) maxCount = r.getCount();
        }
        for (ChartRow r : rows) {
            r.setPercent(max1.signum() == 0 ? 0
                : (int) Math.round(r.getAmount().doubleValue() * 100.0 / max1.doubleValue()));
            if (max2.signum() > 0) {
                r.setPercent2((int) Math.round(r.getAmount2().doubleValue() * 100.0 / max2.doubleValue()));
            } else {
                r.setPercent2(maxCount == 0 ? 0 : (int) Math.round(r.getCount() * 100.0 / maxCount));
            }
        }
        return rows;
    }
}
