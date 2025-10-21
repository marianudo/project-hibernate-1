package com.game.repository;

import com.game.entity.Player;
import jakarta.annotation.PreDestroy;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository(value = "db")
public class PlayerRepositoryDB implements IPlayerRepository {

  public PlayerRepositoryDB() {}

  @Override
  public List<Player> getAll(int pageNumber, int pageSize) {
    return HibernateUtil.runInTransactionAndGet(
        session ->
            session
                .createQuery("FROM Player ORDER BY id", Player.class)
                .setFirstResult((pageNumber * pageSize) + 1)
                .setMaxResults(pageSize)
                .getResultList());
  }

  @Override
  public int getAllCount() {
    Long count =
        HibernateUtil.runInTransactionAndGet(
            session ->
                session
                    .createQuery("SELECT COUNT(*) FROM Player", Long.class)
                    .getResultList()
                    .get(0));
    System.out.printf("Total number of players: %d%n", count);
    return count.intValue();
  }

  @Override
  public Player save(Player player) {
    return null;
  }

  @Override
  public Player update(Player player) {
    return null;
  }

  @Override
  public Optional<Player> findById(long id) {
    return Optional.empty();
  }

  @Override
  public void delete(Player player) {}

  @PreDestroy
  public void beforeStop() {}
}
