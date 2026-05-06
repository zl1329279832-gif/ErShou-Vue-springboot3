# Admin Dashboard Stats UI Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Replace the default admin homepage and simple stats page with a business dashboard for the second-hand trading system.

**Architecture:** Extend the existing `/ershou/stats/dashboard` endpoint to return real aggregate, distribution, and trend data from the current tables. Rebuild `src/views/index.vue` as an operations overview and `src/views/ershou/stats/index.vue` as a chart-driven analytics page using the existing ECharts dependency and Element UI.

**Tech Stack:** Spring Boot 3, MyBatis XML, Vue 2, Element UI, ECharts 5.

---

## File Structure

- Modify `ershou-system/src/main/java/com/ershou/ershou/domain/vo/ErshouDashboardVo.java`: add nested stat item fields for goods status, order status, category distribution, recent goods trend, recent order trend, and todo list.
- Modify `ershou-system/src/main/java/com/ershou/ershou/mapper/ErshouStatsMapper.java`: add mapper methods for distribution and trend lists.
- Modify `ershou-system/src/main/resources/mapper/ershou/ErshouStatsMapper.xml`: add SQL for the new chart data.
- Modify `ershou-system/src/main/java/com/ershou/ershou/service/impl/ErshouStatsServiceImpl.java`: assemble dashboard response and clamp `recentDays`.
- Modify `ershou-ui/src/views/index.vue`: rebuild admin homepage as business operations overview.
- Modify `ershou-ui/src/views/ershou/stats/index.vue`: rebuild stats page with KPI cards and ECharts charts.

## Task 1: Backend Stats Data

- [ ] Add a nested `StatItem` type and list fields to `ErshouDashboardVo`.
- [ ] Add mapper methods returning `List<ErshouDashboardVo.StatItem>`.
- [ ] Add SQL for goods status, order status, category goods count, daily goods trend, and daily order trend.
- [ ] Populate all new fields in `ErshouStatsServiceImpl.dashboard(int recentDays)`.

## Task 2: Admin Homepage UI

- [ ] Replace default ershou content in `src/views/index.vue`.
- [ ] Fetch `getDashboard(7)` and show core KPIs.
- [ ] Add quick navigation cards for goods audit, goods management, order management, pay records, stats, and front site.
- [ ] Add todo cards from backend counts and compact chart/ratio sections.

## Task 3: Statistics Page UI

- [ ] Fetch `getDashboard(recentDays)` with 7/14/30 day selector.
- [ ] Render all returned KPIs.
- [ ] Use ECharts for order status bar chart, payment donut, category distribution pie chart, and goods/order trend line chart.
- [ ] Add resize and destroy handling for charts.

## Task 4: Verification

- [ ] Run frontend lints/diagnostics for changed Vue files.
- [ ] Run `npm run build:prod` in `ershou-ui`.
- [ ] Attempt `mvn -pl ershou-admin -am -DskipTests compile`; if blocked by Java version, report the exact environment issue.

## Self-Review

- The plan uses only existing libraries and current business tables.
- The homepage and stats page both display real data from the backend.
- No database schema changes are required.
- Super administrator/operator menu permissions remain unchanged.
