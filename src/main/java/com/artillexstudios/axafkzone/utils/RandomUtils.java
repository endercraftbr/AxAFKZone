package com.artillexstudios.axafkzone.utils;

import com.artillexstudios.axafkzone.reward.Reward;
import org.apache.commons.math3.distribution.EnumeratedDistribution;
import org.apache.commons.math3.util.Pair;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class RandomUtils {
    public static Reward randomValue(@NotNull Map<Reward, Double> map) {
        List<Pair<Reward, Double>> list = new ArrayList<>();
        map.forEach((key, value) -> list.add(new Pair<>(key, value)));

        EnumeratedDistribution<Reward> e = new EnumeratedDistribution<>(list);

        return e.sample();
    }

    public static List<Reward> rollIndependent(@NotNull List<Reward> rewards) {
        List<Reward> result = new ArrayList<>();
        for (Reward reward : rewards) {
            if (ThreadLocalRandom.current().nextDouble(100.0) < reward.getChance()) {
                result.add(reward);
            }
        }
        return result;
    }
}
