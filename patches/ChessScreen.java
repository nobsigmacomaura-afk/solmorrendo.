package br.com.solmorrendo.client;

import br.com.solmorrendo.chess.ChessEngine;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class ChessScreen extends Screen {
    private final boolean animalOpponent;
    private final String opponentName;
    private ChessEngine.Position position = ChessEngine.Position.initial();
    private final List<ChessEngine.Position> history = new ArrayList<>();
    private int selected = -1;
    private int boardX, boardY, boardSize, cellSize;

    public ChessScreen(String opponentName, boolean animalOpponent) {
        super(Component.literal("Xadrez do inverno"));
        this.opponentName = opponentName;
        this.animalOpponent = animalOpponent;
        history.add(position);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        boardSize = Math.min(360, Math.min(this.width - 34, this.height - 108));
        boardSize = Math.max(224, boardSize);
        cellSize = boardSize / 8;
        boardSize = cellSize * 8;
        boardX = (this.width - boardSize) / 2;
        boardY = (this.height - boardSize) / 2 + 10;

        String heading = animalOpponent ? "Partida contra: " + opponentName : "Treino solo — jogue pelos dois lados";
        graphics.drawCenteredString(this.font, Component.literal(heading), this.width / 2, 14, 0xFFFFFF);
        graphics.drawCenteredString(this.font, Component.literal(ChessEngine.status(position)), this.width / 2, 29, 0xE8E8E8);

        List<ChessEngine.Move> legal = ChessEngine.legalMoves(position);
        for (int square = 0; square < 64; square++) {
            final int targetSquare = square;
            int file = square & 7, rank = square >> 3;
            int x = boardX + file * cellSize, y = boardY + rank * cellSize;
            boolean light = ((file + rank) & 1) == 0;
            graphics.fill(x, y, x + cellSize, y + cellSize, light ? 0xFFE5D2AE : 0xFF79543C);
            if (square == selected) graphics.fill(x, y, x + cellSize, y + cellSize, 0x887DDC55);
            if (selected >= 0 && legal.stream().anyMatch(m -> m.from() == selected && m.to() == targetSquare)) {
                graphics.fill(x + cellSize / 2 - 4, y + cellSize / 2 - 4,
                        x + cellSize / 2 + 4, y + cellSize / 2 + 4, 0xCC1D6B37);
            }
            char piece = position.at(square);
            if (piece != '.') drawPiece(graphics, piece, x, y, cellSize);
        }

        graphics.drawCenteredString(this.font,
                Component.literal("Clique em uma peça e depois na casa de destino.  U: desfazer  |  R: reiniciar  |  ESC: sair"),
                this.width / 2, boardY + boardSize + 8, 0xDDDDDD);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    // Peças estilizadas em pixel-art: marfim clássico para brancas e obsidiana
    // com detalhes violetas para pretas. Desenhadas em camadas para manter
    // boa leitura mesmo quando o tabuleiro está reduzido.
    private void drawPiece(GuiGraphics g, char piece, int x, int y, int size) {
        boolean white = ChessEngine.isWhite(piece);
        int base = white ? 0xFFF4EBD5 : 0xFF171321;
        int shade = white ? 0xFFB7A889 : 0xFF08070D;
        int accent = white ? 0xFFFFD77A : 0xFF8754C7;
        int cx = x + size / 2;
        int unit = Math.max(2, size / 12);
        int bottom = y + size - unit;
        int left = cx - unit * 3;
        int right = cx + unit * 3;
        String kind = Character.toString(Character.toLowerCase(piece));

        // Base comum, com contorno escuro/claro e friso de destaque.
        g.fill(left - unit, bottom - unit * 2, right + unit, bottom, shade);
        g.fill(left, bottom - unit * 2, right, bottom - unit, base);
        g.fill(left - unit, bottom - unit * 3, right + unit, bottom - unit * 2, accent);

        switch (kind) {
            case "p" -> {
                g.fill(cx - unit * 2, bottom - unit * 7, cx + unit * 2, bottom - unit * 3, base);
                g.fill(cx - unit, bottom - unit * 9, cx + unit, bottom - unit * 7, accent);
                g.fill(cx - unit * 2, bottom - unit * 10, cx + unit * 2, bottom - unit * 8, shade);
            }
            case "r" -> {
                g.fill(cx - unit * 3, bottom - unit * 9, cx + unit * 3, bottom - unit * 3, base);
                g.fill(cx - unit * 4, bottom - unit * 11, cx + unit * 4, bottom - unit * 9, accent);
                g.fill(cx - unit * 4, bottom - unit * 13, cx - unit * 2, bottom - unit * 10, base);
                g.fill(cx - unit, bottom - unit * 13, cx + unit, bottom - unit * 10, base);
                g.fill(cx + unit * 2, bottom - unit * 13, cx + unit * 4, bottom - unit * 10, base);
            }
            case "n" -> {
                g.fill(cx - unit * 3, bottom - unit * 8, cx + unit * 3, bottom - unit * 3, base);
                g.fill(cx - unit * 2, bottom - unit * 12, cx + unit * 3, bottom - unit * 8, base);
                g.fill(cx, bottom - unit * 14, cx + unit * 4, bottom - unit * 11, accent);
                g.fill(cx + unit * 2, bottom - unit * 12, cx + unit * 4, bottom - unit * 10, shade);
                g.fill(cx - unit * 3, bottom - unit * 10, cx - unit, bottom - unit * 7, shade);
            }
            case "b" -> {
                g.fill(cx - unit * 2, bottom - unit * 8, cx + unit * 2, bottom - unit * 3, base);
                g.fill(cx - unit * 2, bottom - unit * 12, cx + unit * 2, bottom - unit * 8, accent);
                g.fill(cx - unit, bottom - unit * 14, cx + unit, bottom - unit * 12, base);
                g.fill(cx - unit * 3, bottom - unit * 11, cx + unit * 3, bottom - unit * 9, shade);
            }
            case "q" -> {
                g.fill(cx - unit * 3, bottom - unit * 9, cx + unit * 3, bottom - unit * 3, base);
                g.fill(cx - unit * 4, bottom - unit * 11, cx + unit * 4, bottom - unit * 9, accent);
                g.fill(cx - unit * 4, bottom - unit * 14, cx - unit * 2, bottom - unit * 11, base);
                g.fill(cx - unit, bottom - unit * 15, cx + unit, bottom - unit * 11, base);
                g.fill(cx + unit * 2, bottom - unit * 14, cx + unit * 4, bottom - unit * 11, base);
            }
            case "k" -> {
                g.fill(cx - unit * 3, bottom - unit * 9, cx + unit * 3, bottom - unit * 3, base);
                g.fill(cx - unit * 4, bottom - unit * 11, cx + unit * 4, bottom - unit * 9, accent);
                g.fill(cx - unit, bottom - unit * 16, cx + unit, bottom - unit * 10, accent);
                g.fill(cx - unit * 3, bottom - unit * 14, cx + unit * 3, bottom - unit * 12, accent);
            }
            default -> { }
        }
        // Brilho lateral para dar volume de peça esculpida.
        g.fill(left, bottom - unit * 6, left + unit, bottom - unit * 3, white ? 0xFFFFFFFF : 0xFFB18AE8);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        if (animalOpponent && !position.whiteToMove) return true;
        if (mouseX < boardX || mouseY < boardY || mouseX >= boardX + boardSize || mouseY >= boardY + boardSize) {
            selected = -1;
            return true;
        }
        int file = (int) ((mouseX - boardX) / cellSize);
        int rank = (int) ((mouseY - boardY) / cellSize);
        int target = rank * 8 + file;
        List<ChessEngine.Move> legal = ChessEngine.legalMoves(position);
        if (selected >= 0) {
            ChessEngine.Move chosen = legal.stream().filter(m -> m.from() == selected && m.to() == target)
                    .findFirst().orElse(null);
            if (chosen != null) {
                makeMove(chosen);
                selected = -1;
                if (animalOpponent && !position.whiteToMove && !ChessEngine.legalMoves(position).isEmpty()) {
                    ChessEngine.Move reply = ChessEngine.chooseComputerMove(position);
                    if (reply != null) makeMove(reply);
                }
                return true;
            }
        }
        char clicked = position.at(target);
        if (clicked != '.' && ChessEngine.isWhite(clicked) == position.whiteToMove) selected = target;
        else selected = -1;
        return true;
    }

    private void makeMove(ChessEngine.Move move) {
        position = ChessEngine.apply(position, move);
        history.add(position);
    }

    private void undo() {
        if (history.size() <= 1) return;
        history.remove(history.size() - 1);
        if (animalOpponent && history.size() > 1 && !history.get(history.size() - 1).whiteToMove) {
            history.remove(history.size() - 1);
        }
        position = history.get(history.size() - 1);
        selected = -1;
    }

    private void restart() {
        position = ChessEngine.Position.initial();
        history.clear();
        history.add(position);
        selected = -1;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_U) { undo(); return true; }
        if (keyCode == GLFW.GLFW_KEY_R) { restart(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
