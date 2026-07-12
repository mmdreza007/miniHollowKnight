package io.github.hollow.Controllers;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.hollow.models.FalseKnightModel;
import io.github.hollow.models.FalseKnightModel.Move;
import io.github.hollow.models.FalseKnightModel.State;
import io.github.hollow.models.PlayerModel;
import io.github.hollow.models.Save;
import io.github.hollow.models.enums.Achievement;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FalseKnightController {
    private static final Random random = new Random();

    private static final float CLOSE_RANGE = 260f;
    private static final float MEDIUM_RANGE = 600f;

    private static final float DEFENSIVE_LEAP_DAMAGE_THRESHOLD_RATIO = 0.12f;

    private static final float FALL_GRAVITY = 750f;

    public static boolean update(float delta, FalseKnightModel boss, PlayerModel player,
                                 PlayerPhysicsController physicsController, List<Rectangle> solids,
                                 Rectangle bossRoom, Rectangle bossRoomDoor, boolean doorAlreadyClosed, Save save) {

        boss.update(delta);
        boss.addStateTimer(delta);
        boss.tickDamageWindow(delta);
        boss.updateWave(delta, bossRoom);

        boss.getVelocity().y -= FALL_GRAVITY * delta;

        if (boss.getState() == State.RUN) {
            boss.getVelocity().x = boss.getFacingDirection() * boss.getMoveSpeed() * 1.6f;
        }
        else if (boss.getState() != State.JUMP) {
            boss.getVelocity().x = 0;
        }
        moveWithCollision(boss, delta, solids);

        boolean shouldCloseDoor = doorAlreadyClosed;

        if (!doorAlreadyClosed && bossRoom != null) {
            float playerCenterX = player.getCharPos().x + PlayerModel.getCharWidth() / 2f;
            boolean triggered = playerEnteredQuarter(playerCenterX, bossRoom, bossRoomDoor);
            if (triggered) shouldCloseDoor = true;
        }

        if (boss.getState() == State.DEATH_FALL|| boss.getState() == State.DEATH_LAND || boss.isDead()) {
            handleDeath(boss, delta, solids, save);
            return shouldCloseDoor;
        }

        if (canBeInterruptedForDefensiveLeap(boss) &&
            boss.getRecentDamage() >= boss.maxHealthFraction(DEFENSIVE_LEAP_DAMAGE_THRESHOLD_RATIO)) {
            startMove(boss, Move.DEFENSIVE_LEAP, player);
            boss.clearRecentDamage();
        }

        switch (boss.getState()) {
            case IDLE:
                if (boss.getStateTimer() >= boss.getActionCooldown()) {
                    Move next = chooseNextMove(boss, player);
                    float dir = Math.signum(player.getCharPos().x - boss.getPosition().x);
                    int wantFacing = dir == 0 ? boss.getFacingDirection() : (int) dir;

                    if (wantFacing != boss.getFacingDirection()) {
                        boss.setPendingMove(next);
                        boss.setState(State.TURN);
                    }
                    else {
                        startMove(boss, next, player);
                    }
                }
                break;

            case TURN:
                if (boss.getStateTimer() >= 0.15f) {
                    float dir = Math.signum(player.getCharPos().x - boss.getPosition().x);
                    if (dir != 0) boss.setFacingDirection((int) dir);

                    Move pending = boss.getPendingMove();
                    boss.setPendingMove(null);

                    if (pending != null) {
                        startMove(boss, pending, player);
                    }
                    else {
                        boss.setState(State.IDLE);
                    }
                }
                break;

            case RUN_ANTIC:
                if (boss.getStateTimer() >= 0.25f) {
                    boss.setState(State.RUN);
                    boss.setChargeTarget(new Vector2(player.getCharPos().x, player.getCharPos().y));
                }
                break;

            case RUN:
                if (boss.getStateTimer() >= 1.1f || reachedChargeTarget(boss) || boss.getVelocity().x == 0) {
                    boss.setState(State.IDLE);
                    boss.getVelocity().x = 0;
                }
                break;

            case JUMP_ANTIC:
                if (boss.getStateTimer() >= 0.3f) {
                    boss.setState(State.JUMP);
                    float dir = Math.signum(player.getCharPos().x - boss.getPosition().x);
                    if (dir != 0)
                        boss.setFacingDirection((int) dir);

                    if (boss.getLastMove() == Move.JUMP_SLAM) {
                        boss.getVelocity().set(dir * boss.getMoveSpeed() * 0.6f, 800);
                    }
                    else {
                        boss.getVelocity().set(dir * boss.getMoveSpeed() * 1.6f, 650);
                    }
                }
                break;

            case JUMP:
                if (landedOnGround(boss, solids)) {
                    if (boss.getLastMove() == Move.JUMP_SLAM) {
                        boss.setState(State.JUMP_ATTACK);
                        boss.spawnWave(boss.getPosition().x + boss.getBounds().width / 2f,
                            boss.getPosition().y, boss.getFacingDirection());
                    }
                    else {
                        boss.setState(State.LAND);
                    }
                    boss.getVelocity().set(0, 0);
                }
                break;

            case JUMP_ATTACK:
                if (boss.getStateTimer() >= 0.2f) {
                    boss.setState(State.LAND);
                }
                break;

            case LAND:
                if (boss.getStateTimer() >= 0.3f) {
                    boss.setState(State.IDLE);
                }
                break;

            case ATTACK_ANTIC:
                if (boss.getStateTimer() >= 0.35f) {
                    boss.setState(State.ATTACK);
                }
                break;

            case ATTACK:
                if (boss.getStateTimer() >= 0.2f) {
                    boss.setState(State.ATTACK_RECOVER);
                }
                break;

            case ATTACK_RECOVER:
                if (boss.getStateTimer() >= 0.4f) {
                    boss.setState(State.IDLE);
                }
                break;

            case STUN_FALL:
                if (boss.getStateTimer() >= 0.5f) {
                    boss.setState(State.BODY);
                }
                break;

            case BODY:
                break;

            case DEATH_HIT:
                if (boss.getStateTimer() >= 0.3f) {
                    boss.setState(State.BODY);
                }
                break;

            case STUN_RECOVER:
                if (boss.getStateTimer() >= 1.0f) {
                    boss.enterPhaseTwo();
                }
                break;

            default:
                break;
        }

        return shouldCloseDoor;
    }

    private static boolean playerEnteredQuarter(float playerCenterX, Rectangle bossRoom, Rectangle bossRoomDoor) {
        float quarterWidth = bossRoom.width * 0.25f;

        boolean doorOnLeft = bossRoomDoor == null ||
            (bossRoomDoor.x + bossRoomDoor.width / 2f) <= (bossRoom.x + bossRoom.width / 2f);

        if (doorOnLeft) {
            return playerCenterX >= bossRoom.x + quarterWidth;
        } else {
            return playerCenterX <= bossRoom.x + bossRoom.width - quarterWidth;
        }
    }

    private static boolean canBeInterruptedForDefensiveLeap(FalseKnightModel boss) {
        State s = boss.getState();
        return s != State.STUN_FALL && s != State.BODY && s != State.DEATH_HIT &&
            s != State.STUN_RECOVER && s != State.DEATH_FALL && s != State.DEATH_LAND && s != State.DEAD &&
            s != State.JUMP && s != State.JUMP_ATTACK;
    }

    private static void handleDeath(FalseKnightModel boss, float delta, List<Rectangle> solids, Save save) {
        if (boss.getState() == State.DEATH_FALL) {
            if (landedOnGround(boss, solids)) {
                boss.setState(State.DEATH_LAND);
                boss.getVelocity().set(0, 0);
            }
        }
        else if (boss.getState() == State.DEATH_LAND) {
            if (boss.getStateTimer() >= 1.1f) {
                boss.setState(State.DEAD);
                AchievementManager.onBossDefeated(Achievement.DEFEAT_FALSE_KNIGHT);
                AchievementManager.onGameEnded(save);
            }
        }
    }

    private static Move chooseNextMove(FalseKnightModel boss, PlayerModel player) {
        float distance = Math.abs((player.getCharPos().x) - boss.getPosition().x);

        List<Move> pool = new ArrayList<>();
        List<Float> weights = new ArrayList<>();

        addWeighted(pool, weights, Move.MACE_SLAM, distance <= CLOSE_RANGE ? 5f : distance <= MEDIUM_RANGE ? 1.5f : 0.3f);
        addWeighted(pool, weights, Move.CHARGE_RUN, distance > MEDIUM_RANGE ? 5f : distance > CLOSE_RANGE ? 2f : 0.2f);
        addWeighted(pool, weights, Move.OFFENSIVE_LEAP, distance > CLOSE_RANGE ? 4f : 0.5f);

        if (boss.getPhase() == 2) {
            addWeighted(pool, weights, Move.JUMP_SLAM, distance > CLOSE_RANGE ? 3.5f : 1f);
        }

        if (boss.getLastMove() != null) {
            int idx = pool.indexOf(boss.getLastMove());
            if (idx >= 0 && pool.size() > 1) {
                if (boss.getLastMoveRepeatCount() >= 2) {
                    pool.remove(idx);
                    weights.remove(idx);
                } else if (boss.getLastMoveRepeatCount() >= 1) {
                    weights.set(idx, weights.get(idx) * 0.15f);
                }
            }
        }

        return weightedPick(pool, weights);
    }

    private static void addWeighted(List<Move> pool, List<Float> weights, Move move, float weight) {
        if (weight <= 0) return;
        pool.add(move);
        weights.add(weight);
    }

    private static Move weightedPick(List<Move> pool, List<Float> weights) {
        float total = 0f;
        for (float w : weights) total += w;
        float roll = random.nextFloat() * total;
        float cumulative = 0f;
        for (int i = 0; i < pool.size(); i++) {
            cumulative += weights.get(i);
            if (roll <= cumulative) return pool.get(i);
        }
        return pool.get(pool.size() - 1);
    }

    private static void startMove(FalseKnightModel boss, Move move, PlayerModel player) {
        boss.setLastMove(move);

        float dir = Math.signum(player.getCharPos().x - boss.getPosition().x);
        if (dir != 0)
            boss.setFacingDirection((int) dir);

        ScreenShake.trigger(7f, 0.2f);

        switch (move) {
            case MACE_SLAM:
                boss.setState(State.ATTACK_ANTIC);
                break;
            case CHARGE_RUN:
                boss.setState(State.RUN_ANTIC);
                break;
            case OFFENSIVE_LEAP:
            case JUMP_SLAM:
                boss.setState(State.JUMP_ANTIC);
                break;
            case DEFENSIVE_LEAP:
                boss.setState(State.JUMP);
                float away = dir == 0 ? -boss.getFacingDirection() : -dir;
                boss.getVelocity().set(away * boss.getMoveSpeed() * 1.2f, 620);
                break;
        }
    }

    private static void runChargeStep(FalseKnightModel boss, float delta, List<Rectangle> solids) {
        float dir = boss.getFacingDirection();
        boss.getVelocity().x = dir * boss.getMoveSpeed() * 1.6f;

        moveWithCollision(boss, delta, solids);

        if (boss.getVelocity().x == 0) {
            boss.setState(State.IDLE);
        }
    }

    private static boolean reachedChargeTarget(FalseKnightModel boss) {
        Vector2 target = boss.getChargeTarget();
        return target != null && Math.abs(target.x - boss.getPosition().x) < 20f;
    }

    private static boolean landedOnGround(FalseKnightModel boss, List<Rectangle> solids) {
        Rectangle feet = new Rectangle(boss.getHitbox().x, boss.getHitbox().y - 4, boss.getHitbox().width, 6);
        for (Rectangle solid : solids) {
            if (boss.getVelocity().y <= 0 && feet.overlaps(solid)) return true;
        }
        return false;
    }

    private static void moveWithCollision(FalseKnightModel boss, float delta, List<Rectangle> solids) {
        float dx = boss.getVelocity().x * delta;
        if (dx != 0) {
            boss.getPosition().x += dx;
            syncBounds(boss);
            Rectangle b = boss.getHitbox();

            float offsetX = b.x - boss.getPosition().x;

            for (Rectangle solid : solids) {
                if (b.overlaps(solid)) {
                    if (dx > 0) {
                        boss.getPosition().x = solid.x - b.width - offsetX;
                    }
                    else {
                        boss.getPosition().x = solid.x + solid.width - offsetX;
                    }

                    boss.getVelocity().x = 0;
                    syncBounds(boss);
                    b = boss.getHitbox();
                }
            }
        }

        float dy = boss.getVelocity().y * delta;
        if (dy != 0) {
            boss.getPosition().y += dy;
            syncBounds(boss);
            Rectangle b = boss.getHitbox();

            float offsetY = b.y - boss.getPosition().y;

            for (Rectangle solid : solids) {
                if (b.overlaps(solid)) {
                    if (dy > 0) {
                        boss.getPosition().y = solid.y - b.height - offsetY;
                    }
                    else {
                        boss.getPosition().y = solid.y + solid.height - offsetY;
                    }
                    boss.getVelocity().y = 0;
                    syncBounds(boss);
                    b = boss.getHitbox();
                }
            }
        }
    }

    private static void syncBounds(FalseKnightModel boss) {
        boss.getBounds().setPosition(boss.getPosition().x, boss.getPosition().y);
    }
}
