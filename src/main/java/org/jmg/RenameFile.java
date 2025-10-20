package org.jmg;


import org.jmg.services.RenameService;

import java.util.Scanner;

public class RenameFile {
    static void main() {
        RenameService renameService = new RenameService();
        Scanner scanner = new Scanner(System.in);

        System.out.print("Entrez le chemain du dossier : ");
        String repo = scanner.nextLine();

        System.out.print("Entrez le mot a remplacer : ");
        String findWord = scanner.nextLine();

        System.out.print("Entrez le mot de remplacement: ");
        String newWord = scanner.nextLine();

        scanner.close();

        renameService.start(repo, findWord, newWord);
    }
}
