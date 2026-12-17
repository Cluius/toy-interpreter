package interpreter.repository;

import interpreter.exceptions.MyException;
import interpreter.exceptions.RepositoryException;
import interpreter.model.PrgState;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class Repository implements IRepository {
    private List<PrgState> prgList = new ArrayList<>();
    private final String logFilePath;

    public Repository(PrgState initialProgram, String logFilePath) {
        this.prgList.add(initialProgram);
        this.logFilePath = logFilePath;
    }

    @Override
    public List<PrgState> getPrgList() {
        return new ArrayList<>(prgList);
    }

    @Override
    public void setPrgList(List<PrgState> prgList) {
        this.prgList = new ArrayList<>(prgList);
    }

    @Override
    public void logPrgStateExec(PrgState state) throws MyException {
        try (var out = new PrintWriter(new BufferedWriter(new FileWriter(logFilePath, true)))) {
            out.println(state.toLogString());
            out.println("----------------------------------------");
        } catch (IOException e) {
            throw new RepositoryException("cannot write log file " + logFilePath + ": " + e.getMessage());
        }
    }
}