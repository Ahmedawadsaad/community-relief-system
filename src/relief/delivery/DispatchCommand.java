package relief.delivery;

public interface DispatchCommand {

    String describe();

    void execute() throws Exception;
}
