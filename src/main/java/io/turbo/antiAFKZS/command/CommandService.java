package io.turbo.antiAFKZS.command;

import io.turbo.antiAFKZS.AntiAFK;
import org.incendo.cloud.annotations.AnnotationParser;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.paper.PaperCommandManager;
import org.incendo.cloud.paper.util.sender.PaperSimpleSenderMapper;
import org.incendo.cloud.paper.util.sender.Source;

public class CommandService {
    public static final CommandService instance = new CommandService();
    private final PaperCommandManager<Source> manager;

    private CommandService() {
        this.manager = PaperCommandManager.builder(PaperSimpleSenderMapper.simpleSenderMapper())
                .executionCoordinator(ExecutionCoordinator.simpleCoordinator())
                .buildOnEnable(AntiAFK.getInstance());
    }

    public void configure() {
        new AnnotationParser<>(manager, Source.class)
                .parse(new AntiAFKCommand());
    }
}