package org.example.sbwf2.cmd;

public interface OperationCommandHandler<C extends OperationCommand> {

    String getSupportedType();

    void execute(C command);
}