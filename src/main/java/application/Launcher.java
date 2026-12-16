package application;

/**
 * Llançador de l'aplicació. Serveix per a poder executar el joc des d'un
 * <em>classpath</em> (per exemple, la distribució generada per Gradle amb
 * {@code installDist}): si la classe principal hereta directament de
 * {@code javafx.application.Application}, el llançador de Java exigeix JavaFX
 * al <em>module path</em> i falla amb «JavaFX runtime components are missing».
 * Cridar {@link Main} des d'una classe que no hereta d'{@code Application}
 * evita aquesta comprovació.
 */
public class Launcher {

    /**
     * Arranca el joc delegant a {@link Main}.
     *
     * @param args arguments de la línia d'ordres
     */
    public static void main(String[] args) {
        Main.main(args);
    }
}
