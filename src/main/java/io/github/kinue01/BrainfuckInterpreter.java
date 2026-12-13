package io.github.kinue01;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import org.antlr.v4.runtime.misc.ParseCancellationException;

import io.github.kinue01.model.OpCode;
import io.github.kinue01.parser.BrainfuckBaseVisitor;
import io.github.kinue01.parser.BrainfuckParser.CommandContext;
import io.github.kinue01.parser.BrainfuckParser.LoopContext;
import io.github.kinue01.parser.BrainfuckParser.StatementContext;

public class BrainfuckInterpreter extends BrainfuckBaseVisitor<Object> {
    private final BrainfuckVirtualMachine vm = new BrainfuckVirtualMachine();

    private final List<OpCode> operations = new ArrayList<>();
    private final List<Integer> args = new ArrayList<>();
    private final Deque<Integer> loopStack = new ArrayDeque<>();

    private int cursor = 0;

    private void emit(OpCode op, int arg) { operations.add(op); args.add(arg); }

    private void flush() {
        if (cursor != 0) { emit(OpCode.MOVE, cursor); cursor = 0; }
    }

    @Override
    public Object visitLoop(LoopContext ctx) {
        flush();

        if (isClearLoop(ctx)) {
            emit(OpCode.SET, 0);
            return null;
        }
        
        if (isScanLoop(ctx)) {
            CommandContext cmd = ctx.statement(0).command();
            int dir = !cmd.GT().isEmpty() ? cmd.GT().size() : -cmd.LT().size();
            emit(OpCode.SCAN, dir);
            return null; 
        }

        int jzIndex = operations.size();
        emit(OpCode.JZ, -1);
        loopStack.push(jzIndex);

        for (StatementContext s : ctx.statement()) visitStatement(s);

        flush();

        int jnzIndex = operations.size();
        emit(OpCode.JNZ, -1);

        int openedAt = loopStack.pop();
        args.set(openedAt, jnzIndex);
        args.set(jnzIndex, openedAt);
        return null;
    }

    @Override
    public Object visitCommand(CommandContext ctx) {
        if (!ctx.GT().isEmpty())    cursor += ctx.GT().size();
        else if (!ctx.LT().isEmpty()) cursor -= ctx.LT().size();
        else if (!ctx.PLUS().isEmpty())  emitAdd(ctx.PLUS().size());
        else if (!ctx.MINUS().isEmpty()) emitAdd(-ctx.MINUS().size());
        else if (ctx.DOT() != null)   { flush(); emit(OpCode.OUT, 0); }
        else if (ctx.COMMA() != null) { flush(); emit(OpCode.IN, 0); }
        else throw new ParseCancellationException("bad command");
        return null;
    }

    private void emitAdd(int delta) {
        if (cursor >= -128 && cursor <= 127 && delta >= -128 && delta <= 127) {
            // [unused:8][delta:8][offset:8][unused:8]
            emit(OpCode.ADD_AT, ((delta & 0xFF) << 16) | ((cursor & 0xFF) << 8));
        } else {
            // rare: cursor or delta out of packed range — fall back to MOVE + INC/DEC
            if (cursor != 0) { emit(OpCode.MOVE, cursor); cursor = 0; }
            if (delta > 0)      emit(OpCode.INC, delta);
            else if (delta < 0) emit(OpCode.DEC, -delta);
        }
    }

    private boolean isClearLoop(LoopContext ctx) {
        List<StatementContext> stmts = ctx.statement();
        if (stmts.size() != 1) return false;              // body must be exactly one statement
        CommandContext cmd = stmts.get(0).command();
        if (cmd == null) return false;                    // it's a nested loop

        // exactly one + or exactly one -, and nothing else
        boolean onePlus  = cmd.PLUS().size()  == 1 && cmd.MINUS().isEmpty();
        boolean oneMinus = cmd.MINUS().size() == 1 && cmd.PLUS().isEmpty();
        if (!onePlus && !oneMinus) return false;

        // reject any other command in the same command node
        if (!cmd.GT().isEmpty() || !cmd.LT().isEmpty()) return false;
        if (cmd.DOT() != null || cmd.COMMA() != null)   return false;

        return true;
    }

    private boolean isScanLoop(LoopContext ctx) {
        List<StatementContext> stmts = ctx.statement();
        if (stmts.size() != 1) return false;
        CommandContext cmd = stmts.get(0).command();
        if (cmd == null) return false;
        if (!cmd.PLUS().isEmpty() || !cmd.MINUS().isEmpty()) return false;
        if (cmd.DOT() != null || cmd.COMMA() != null) return false;
        // pure >-run or pure <-run, nonempty
        return !cmd.GT().isEmpty() ^ !cmd.LT().isEmpty();
    }

    public void run() {
        flush();

        vm.run(operations.toArray(new OpCode[0]), args.stream().mapToInt(Integer::intValue).toArray());
    }
}
