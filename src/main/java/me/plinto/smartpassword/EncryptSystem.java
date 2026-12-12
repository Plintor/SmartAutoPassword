package me.plinto.smartpassword;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class EncryptSystem {
    private EncryptSystem() {
    }

    public static String encrypt(String text) {
        String replaced = text
                .replace("A", "_;.......;.;;........_").replace("a", "_.;......;......;...._")
                .replace("B", "_;......;.....;..;..._").replace("b", "_....;............;._")
                .replace("C", "_..;..........;....._").replace("c", "_.;......;;.........._")
                .replace("D", "_......;...;;;......_").replace("d", "_................._")
                .replace("E", "_.......;.........._").replace("e", "_..;.....;.....;...._")
                .replace("F", "_.......;....;......_").replace("f", "_........;........._")
                .replace("G", "_...;..........;...._").replace("g", "_,,...;....;...._")
                .replace("H", "_.,,.;........._").replace("h", "_..,,.;.....;...._")
                .replace("I", "_...,,........._").replace("i", "_...,,..:......;_")
                .replace("J", "_;...:.,,........_").replace("j", "_.....,,..;....._")
                .replace("K", "_..:....,,......_").replace("k", "_.......,,....._")
                .replace("L", "_..:......,,...._").replace("l", "_...:......,,..._")
                .replace("M", "_....:....:..,,.._").replace("m", "_...:........,,._")
                .replace("N", "_...:.........,,_").replace("n", "_,,,...:........._")
                .replace("O", "_.,,,..........._").replace("o", "_..,,,.....:....._")
                .replace("P", "_...,:,,....:....._").replace("p", "_....,,,.......:._")
                .replace("Q", "_.....,,,......._").replace("q", "_..:....,,,......_")
                .replace("R", "_.......,,,....._").replace("r", "_....:....,,,...._")
                .replace("S", "_.........,,,.._").replace("s", "_..........,,,..._")
                .replace("T", "_.....::......,,,.._").replace("t", "_..........:..,,,._")
                .replace("U", "_..:...........,,,_").replace("u", "_.:...:..::......_")
                .replace("V", "_.:.....:...:...._").replace("v", "_.:..........:.._")
                .replace("W", "_....:........._").replace("w", "_.:....:..::..:...._")
                .replace("X", "_...:..::....:...._").replace("x", "_...:..::....:...:._")
                .replace("Y", "_..:.:....:......_").replace("y", "_.:...::...:....:.._")
                .replace("Z", "_...::..:...:....._").replace("z", "_..:.:.:::.....:...._");
        return Base64.getEncoder().encodeToString(replaced.getBytes(StandardCharsets.UTF_8));
    }

    public static String decrypt(String text) {
        try {
            String decoded = new String(Base64.getDecoder().decode(text.getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8);
            return decoded
                    .replace("_;.......;.;;........_", "A").replace("_.;......;......;...._", "a")
                    .replace("_;......;.....;..;..._", "B").replace("_....;............;._", "b")
                    .replace("_..;..........;....._", "C").replace("_.;......;;.........._", "c")
                    .replace("_......;...;;;......_", "D").replace("_................._", "d")
                    .replace("_.......;.........._", "E").replace("_..;.....;.....;...._", "e")
                    .replace("_.......;....;......_", "F").replace("_........;........._", "f")
                    .replace("_...;..........;...._", "G").replace("_,,...;....;...._", "g")
                    .replace("_.,,.;........._", "H").replace("_..,,.;.....;...._", "h")
                    .replace("_...,,........._", "I").replace("_...,,..:......;_", "i")
                    .replace("_;...:.,,........_", "J").replace("_.....,,..;....._", "j")
                    .replace("_..:....,,......_", "K").replace("_.......,,....._", "k")
                    .replace("_..:......,,...._", "L").replace("_...:......,,..._", "l")
                    .replace("_....:....:..,,.._", "M").replace("_...:........,,._", "m")
                    .replace("_...:.........,,_", "N").replace("_,,,...:........._", "n")
                    .replace("_.,,,..........._", "O").replace("_..,,,.....:....._", "o")
                    .replace("_...,:,,....:....._", "P").replace("_....,,,.......:._", "p")
                    .replace("_.....,,,......._", "Q").replace("_..:....,,,......_", "q")
                    .replace("_.......,,,....._", "R").replace("_....:....,,,...._", "r")
                    .replace("_.........,,,.._", "S").replace("_..........,,,..._", "s")
                    .replace("_.....::......,,,.._", "T").replace("_..........:..,,,._", "t")
                    .replace("_..:...........,,,_", "U").replace("_.:...:..::......_", "u")
                    .replace("_.:.....:...:...._", "V").replace("_.:..........:.._", "v")
                    .replace("_....:........._", "W").replace("_.:....:..::..:...._", "w")
                    .replace("_...:..::....:...._", "X").replace("_...:..::....:...:._", "x")
                    .replace("_..:.:....:......_", "Y").replace("_.:...::...:....:.._", "y")
                    .replace("_...::..:...:....._", "Z").replace("_..:.:.:::.....:...._", "z");
        } catch (IllegalArgumentException e) {
            return "";
        }
    }
}
