package hu.blackbelt.judo.tatami.client.workflow;

import hu.blackbelt.judo.tatami.core.workflow.work.*;

import java.util.function.Supplier;

public class CheckWork implements Work {

    final Supplier<Boolean> check;
    final String name;

    CheckWork(Supplier<Boolean> check, String name) {
        this.check = check;
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public WorkReport call() {
        try {
            if (check.get()) {
                return new DefaultWorkReport(WorkStatus.COMPLETED);
            } else {
                return new DefaultWorkReport(WorkStatus.FAILED, new IllegalStateException("Failed to run: " + getName()));
            }
        } catch (Exception e) {
            return new DefaultWorkReport(WorkStatus.FAILED, e);
        }
    }
}
