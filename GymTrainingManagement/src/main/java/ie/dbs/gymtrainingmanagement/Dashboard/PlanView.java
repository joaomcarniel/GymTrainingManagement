package ie.dbs.gymtrainingmanagement.Dashboard;

import ie.dbs.gymtrainingmanagement.WorkoutPlan.WorkoutPlan;
import ie.dbs.gymtrainingmanagement.WorkoutPlanItem.WorkoutPlanItem;

import java.util.List;

/** One workout plan together with its exercise rows, ready to show on the dashboard. */
public class PlanView {
    private final WorkoutPlan plan;
    private final List<WorkoutPlanItem> items;

    public PlanView(WorkoutPlan plan, List<WorkoutPlanItem> items) {
        this.plan = plan;
        this.items = items;
    }

    public WorkoutPlan getPlan() {
        return plan;
    }

    public List<WorkoutPlanItem> getItems() {
        return items;
    }
}
