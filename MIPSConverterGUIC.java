
import java.awt.*;
import java.util.*; 
import javax.swing.*;


//Ege Germen
//MIPS course final school project

public class MIPSConverterGUIC extends JFrame {
    private JTextArea inputArea;
    private JTextArea outputArea;
    private JButton convertButton;
    private Map<String, Integer> labelAddressMap;
    private final int startAddress = 0x00400000;

    public MIPSConverterGUIC() {
        setTitle("MIPS to Machine Code Converter");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 400);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel titleLabel = new JLabel("MIPS to Machine Code Converter", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 18));
        titleLabel.setBounds(0, 10, 900, 30);
        add(titleLabel);

        inputArea = new JTextArea();
        inputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane inputScroll = new JScrollPane(inputArea);
        inputScroll.setBounds(50, 60, 250, 230);
        inputScroll.setBorder(BorderFactory.createTitledBorder("                      MIPS Assembly"));
        add(inputScroll);

        outputArea = new JTextArea();
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        outputArea.setEditable(false);
        JScrollPane outputScroll = new JScrollPane(outputArea);
        outputScroll.setBounds(600, 60, 250, 230);
        outputScroll.setBorder(BorderFactory.createTitledBorder("Address                  Machine Code"));
        add(outputScroll);

        convertButton = new JButton("Convert");
        convertButton.setBounds(390, 150, 100, 40);
        convertButton.addActionListener(e -> convertAssemblyToMachineCode());
        add(convertButton);
    }

    private void convertAssemblyToMachineCode() {
        outputArea.setText("");
        String[] lines = inputArea.getText().split("\\n");
        labelAddressMap = new HashMap<>();
        int address = startAddress;

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;
            if (line.contains(":")) {
                String label = line.substring(0, line.indexOf(":")).trim();
                labelAddressMap.put(label, address);
            }
            address += 4;
        }

        address = startAddress;
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;
            if (line.contains(":")) {
                line = line.substring(line.indexOf(":") + 1).trim();
                if (line.isEmpty()) {
                    address += 4;
                    continue;
                }
            }
            String machineCode = translateInstruction(line, address);
            outputArea.append(String.format("0x%08X : %s\n", address, machineCode));
            address += 4;
        }
    }

    private String translateInstruction(String line, int address) {
        String[] Piece = line.split("[\\s,()]+");
        String instr = Piece[0];

        switch (instr) {
            case "add": {
                int rd = registerToNumber(Piece[1]);
                int rs = registerToNumber(Piece[2]);
                int rt = registerToNumber(Piece[3]);
                return toHexRType(0, rs, rt, rd, 0, 0x20);
            }
            case "sub": {
                int rd = registerToNumber(Piece[1]);
                int rs = registerToNumber(Piece[2]);
                int rt = registerToNumber(Piece[3]);
                return toHexRType(0, rs, rt, rd, 0, 0x22);
            }
            case "and": {
                int rd = registerToNumber(Piece[1]);
                int rs = registerToNumber(Piece[2]);
                int rt = registerToNumber(Piece[3]);
                return toHexRType(0, rs, rt, rd, 0, 0x24);
            }
            case "or": {
                int rd = registerToNumber(Piece[1]);
                int rs = registerToNumber(Piece[2]);
                int rt = registerToNumber(Piece[3]);
                return toHexRType(0, rs, rt, rd, 0, 0x25);
            }
            case "sll": {
                int rd = registerToNumber(Piece[1]);
                int rt = registerToNumber(Piece[2]);
                int shamt = Integer.parseInt(Piece[3]);
                return toHexRType(0, 0, rt, rd, shamt, 0x00);
            }
            case "srl": {
                int rd = registerToNumber(Piece[1]);
                int rt = registerToNumber(Piece[2]);
                int shamt = Integer.parseInt(Piece[3]);
                return toHexRType(0, 0, rt, rd, shamt, 0x02);
            }
            case "sllv": {
                int rd = registerToNumber(Piece[1]);
                int rt = registerToNumber(Piece[2]);
                int rs = registerToNumber(Piece[3]);
                return toHexRType(0, rs, rt, rd, 0, 0x04);
            }
            case "srlv": {
                int rd = registerToNumber(Piece[1]);
                int rt = registerToNumber(Piece[2]);
                int rs = registerToNumber(Piece[3]);
                return toHexRType(0, rs, rt, rd, 0, 0x06);
            }

            case "addi": {
                int rt = registerToNumber(Piece[1]);
                int rs = registerToNumber(Piece[2]);
                int immediate = Integer.parseInt(Piece[3]);
                return toHexIType(0x08, rs, rt, immediate);
            }
            case "lw": {
                int rt = registerToNumber(Piece[1]);
                int offset = Integer.parseInt(Piece[2]);
                int rs = registerToNumber(Piece[3]);
                return toHexIType(0x23, rs, rt, offset);
            }
            case "sw": {
                int rt = registerToNumber(Piece[1]);
                int offset = Integer.parseInt(Piece[2]);
                int rs = registerToNumber(Piece[3]);
                return toHexIType(0x2B, rs, rt, offset);
            }
            case "beq": {
                int rs = registerToNumber(Piece[1]);
                int rt = registerToNumber(Piece[2]);
                String label = Piece[3];
                int targetAddress = labelAddressMap.get(label);
                int offset = (targetAddress - (address + 4)) / 4;
                return toHexIType(0x04, rs, rt, offset);
            }
            case "bne": {
                int rs = registerToNumber(Piece[1]);
                int rt = registerToNumber(Piece[2]);
                String label = Piece[3];
                int targetAddress = labelAddressMap.get(label);
                int offset = (targetAddress - (address + 4)) / 4;
                return toHexIType(0x05, rs, rt, offset);
            }

            case "j": {
                String label = Piece[1];
                int targetAddress = labelAddressMap.get(label);
                int address26 = (targetAddress >> 2) & 0x03FFFFFF;
                return toHexJType(0x02, address26);
            }
            case "jal": {
                String label = Piece[1];
                int targetAddress = labelAddressMap.get(label);
                int address26 = (targetAddress >> 2) & 0x03FFFFFF;
                return toHexJType(0x03, address26);
            }

            default:
                return "Unsupported";
        }
    }

    private int registerToNumber(String reg) {
        switch (reg) {
            case "$zero": return 0;
            case "$at": return 1;
            case "$v0": return 2;
            case "$v1": return 3;
            case "$a0": return 4;
            case "$a1": return 5;
            case "$a2": return 6;
            case "$a3": return 7;
            case "$t0": return 8;
            case "$t1": return 9;
            case "$t2": return 10;
            case "$t3": return 11;
            case "$t4": return 12;
            case "$t5": return 13;
            case "$t6": return 14;
            case "$t7": return 15;
            case "$s0": return 16;
            case "$s1": return 17;
            case "$s2": return 18;
            case "$s3": return 19;
            case "$s4": return 20;
            case "$s5": return 21;
            case "$s6": return 22;
            case "$s7": return 23;
            case "$t8": return 24;
            case "$t9": return 25;
            case "$gp": return 28;
            case "$sp": return 29;
            case "$fp": return 30;
            case "$ra": return 31;
            default: throw new IllegalArgumentException("Unknown register: " + reg);
        }
    }

    private String toHexRType(int opcode, int rs, int rt, int rd, int shamt, int funct) {
        int instruction = (opcode << 26) | (rs << 21) | (rt << 16) | (rd << 11) | (shamt << 6) | funct;
        return String.format("0x%08X", instruction);
    }

    private String toHexIType(int opcode, int rs, int rt, int immediate) {
        int imm = immediate & 0xFFFF;
        int instruction = (opcode << 26) | (rs << 21) | (rt << 16) | imm;
        return String.format("0x%08X", instruction);
    }

    private String toHexJType(int opcode, int address) {
        int instruction = (opcode << 26) | (address & 0x03FFFFFF);
        return String.format("0x%08X", instruction);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MIPSConverterGUIC app = new MIPSConverterGUIC();
            app.setVisible(true);
        });
    }
}

    //Example MIPS code for testing purposes
    /*

            again:  add $t0, $s3, $v0
                    addi $s0, $zero, 4
                    beq $a0, $s0, x1
                    sw $s0, 4($t0)
            x1:     addi $t0, $t0, 4
                    lw $t6, -4($zero)
                    bne $t0, $t1, again


    */
