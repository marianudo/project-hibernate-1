import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.game.entity.Player;
import com.game.entity.Profession;
import com.game.entity.Race;
import com.game.repository.HibernateUtil;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.Test;

public class HibernateDebugTest {
  @Test
  void debug() {
    List<Player> players =
        HibernateUtil.runInTransactionAndGet(
            session ->
                session
                    .createQuery("FROM Player ORDER BY id", Player.class)
                    .setFirstResult(0)
                    .setMaxResults(5)
                    .getResultList());

    System.out.println(players);

    // assertTrue(players.isEmpty());

    HibernateUtil.runInTransaction(
        session -> {
          session.persist(
              new Player(
                  null,
                  "Nius",
                  "Silent Arrival",
                  Race.HOBBIT,
                  Profession.ROGUE,
                  new Date(1244497480000L),
                  false,
                  33));
        });

    List<Player> playersAgain =
        HibernateUtil.runInTransactionAndGet(
            session ->
                session
                    .createQuery("FROM Player ORDER BY id", Player.class)
                    .setFirstResult(3)
                    .getResultList());

    System.out.println(playersAgain);

    assertEquals(1, playersAgain.size());
  }
}
