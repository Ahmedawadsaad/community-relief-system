# Community Relief — Member 1

On Windows extract the entire folder and double-click run.bat (Java 8+). Requests are stored in relief.db beside the launcher. Select a row to process it. Processing records administrative review. Package preparation, stock and volunteer assignment are owned by the other modules.

The GUI and other modules call ReliefRequestFacade.submitRequest, listRequests and processRequest. Each concrete RequestCreator overrides create to instantiate its request type. SQLite JDBC 3.41.2.2 is bundled for offline use.

Rebuild from the project directory with a JDK in cmd.exe:

```
mkdir build
javac -encoding UTF-8 -source 8 -target 8 -d build src\relief\*.java
jar cf lib\relief.jar -C build .
```
