package com.example.doitnow;

public class PlantManager {
    private static int growthPoint = 10; // 成长点数

    public static void addPoint() {
        growthPoint++;
    }

    public static void subtractPoint() {
        growthPoint = Math.max(0, growthPoint - 1);
    }

    public static int getGrowthPoint() {
        return growthPoint;
    }

    public static String getStage() {
        if (growthPoint <= 0) {
            return "枯萎";
        } else if (growthPoint < 5) {
            return "发芽";
        } else if (growthPoint < 10) {
            return "成长";
        } else {
            return "开花";
        }
    }

    public static int getImageRes() {
        if (growthPoint <= 0) {
            return R.drawable.wilted_plant; // 枯萎
        } else if (growthPoint < 5) {
            return R.drawable.plant_sprout; // 发芽
        } else if (growthPoint < 10) {
            return R.drawable.plant_growing; // 成长
        } else {
            return R.drawable.plant_flower; // 开花
        }
    }
}



