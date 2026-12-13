package io.github.kinue01;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import io.github.kinue01.model.OpCode;

public class BrainfuckVirtualMachine {
    private static final int MAX_TAPE_SIZE = 65536;
    private static final int PAD = 10_000;

    private final byte[] tape;
    private int pointer;
    private int pc;

    private final OutputStream out = new BufferedOutputStream(System.out, 1 << 16);

    public BrainfuckVirtualMachine() {
        tape = new byte[PAD + MAX_TAPE_SIZE + PAD];
        pointer = PAD;
        pc = 0;
    }

    public void run(OpCode[] ops, int[] args) {
                while (pc < ops.length) {
                    switch (ops[pc]) {
                        case MOVE:
                            pointer = PAD + Math.floorMod((pointer - PAD) + args[pc], MAX_TAPE_SIZE);
                            break;
                        case INC:
                            tape[pointer] = (byte) (tape[pointer] + args[pc]);
                            break;
                        case DEC:
                            tape[pointer] = (byte) (tape[pointer] - args[pc]);
                            break;
                        case SET:
                            tape[pointer] = (byte) args[pc];
                            break;
                        case OUT:
                            try {
                                out.write((char) (tape[pointer] & 0xFF));
                            } catch (IOException e) {
                                // qweq
                            }
                            break;
                        case IN:
                            try {
                                out.flush();
                            } catch (IOException exception) {
                                //qweq
                            }

                            int b;
                            try {
                                b = System.in.read();
                            } catch (IOException e) {
                                b = -1;
                            }
                            if (b >= 0) {
                                tape[pointer] = (byte) b;
                            }
                            break;
                        case JZ:
                            if (tape[pointer] == 0) pc = args[pc];
                            break;
                        case JNZ:
                            if (tape[pointer] != 0) pc = args[pc];
                            break;
                        case ADD_AT:
                            int packed = args[pc];
                            int offset = (byte) (packed >>> 8);
                            int delta  = (byte) (packed >>> 16);
                            int idx = pointer + offset;
                            tape[idx] = (byte) (tape[idx] + delta);
                            break;
                        case SCAN:
                            int dir = args[pc];
                            while (tape[pointer] != 0) pointer += dir;
                            break;
                        default:
                            break;
                    }

                    ++pc;
                }

                try {
                    out.flush();
                } catch (IOException exception) {
                    // qwe
                }
    }
}
