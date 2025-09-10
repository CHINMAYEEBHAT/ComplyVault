package com.Project1.IngestionAndValidation.command;

public interface Command {
    void execute();
    void undo();
}