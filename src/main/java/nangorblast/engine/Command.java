package nangorblast.engine;

/**
 * Interface Command Pattern untuk memisahkan pembacaan input keyboard dengan eksekusi aksi.
 */
@FunctionalInterface
public interface Command {
    void execute(Game game);
}