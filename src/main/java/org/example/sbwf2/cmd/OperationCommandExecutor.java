package org.example.sbwf2.cmd;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.sbwf2.cmd.cc.CreateCustomerCommand;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class OperationCommandExecutor {

    private final Map<String, OperationCommandHandler<?>> handlers = new HashMap<>();
    private final ObjectMapper objectMapper;

    public OperationCommandExecutor(List<OperationCommandHandler<?>> handlerList,
                                    ObjectMapper objectMapper) {
        handlerList.forEach(h -> handlers.put(h.getSupportedType(), h));
        this.objectMapper = objectMapper;
    }

    public void execute(OperationCommand command) {
        OperationCommandHandler handler = handlers.get(command.getType());
        if (handler == null) {
            throw new IllegalStateException("No handler for command type " + command.getType());
        }
        handler.execute(command);
    }

    public void execute(String commandType, String jsonPayload) {
        Class<? extends OperationCommand> clazz = resolveCommandClass(commandType);
        try {
            OperationCommand cmd = objectMapper.readValue(jsonPayload, clazz);
            execute(cmd);
        } catch (Exception e) {
            throw new RuntimeException("Cannot deserialize command " + commandType, e);
        }
    }

    private Class<? extends OperationCommand> resolveCommandClass(String commandType) {
        return switch (commandType) {
            case "UPDATE_CUSTOMER_LIMIT" -> UpdateCustomerLimitCommand.class;
            case "CREATE_CUSTOMER" -> CreateCustomerCommand.class;
            default -> throw new IllegalArgumentException("Unknown command type " + commandType);
        };
    }
}