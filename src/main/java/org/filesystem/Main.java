package org.filesystem;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        FileSystem fs = new FileSystem();
        Scanner scanner = new Scanner(System.in);

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) continue;
            if (line.equals("exit")) break;

            String[] parts = line.split("\\s+", 3);
            String cmd = parts[0];

            switch (cmd) {
                case "mkfs": fs.mkfs(); break;
                case "mkdir": if(parts.length > 1) fs.mkdir(parts[1]); break;
                case "mkfile": if(parts.length > 2) fs.mkfile(parts[1], Integer.parseInt(parts[2])); break;
                case "ls": fs.ls(); break;
                case "cd": if(parts.length > 1) fs.cd(parts[1]); break;
                case "rm": if(parts.length > 1) fs.rm(parts[1]); break;
                case "find": if(parts.length > 1) fs.find(parts[1]); break;
                case "write": if(parts.length > 2) fs.write(parts[1], parts[2]); break;
                case "read": if(parts.length > 1) fs.read(parts[1]); break;
                case "size": if(parts.length > 1) fs.size(parts[1]); break;
                case "print": if(parts.length > 1) fs.print(parts[1]); break;
                case "printjob": fs.printjob(); break;
                case "undo": fs.undo(); break;
                case "biggest": fs.biggest(); break;
                case "smallest": fs.smallest(); break;
                default: System.out.println("ERR: unknown command");
            }
        }
        scanner.close();
    }
}
