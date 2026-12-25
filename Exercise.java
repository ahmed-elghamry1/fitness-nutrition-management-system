// Model of one row of dbo.Exercise.

public class Exercise {

    private int exerciseId;
    private String name;
    private String description;
    private String muscleGroup;   // CHEST, BACK, SHOULDERS, BICEPS, TRICEPS, LEGS, ABS, FULL_BODY
    private String category;      // STRENGTH, CARDIO, FLEXIBILITY
    private String equipment;
    private String nameAr;
    private String mediaPath;


    public Exercise() {
    }

    public int getExerciseId()
    {
        return exerciseId;
    }
    public void setExerciseId(int exerciseId)
    {
        this.exerciseId = exerciseId;
    }

    public String getName()
    {
        return name;
    }
    public void setName(String name)
    {
        this.name = name;
    }

    public String getDescription()
    {
        return description;
    }
    public void setDescription(String description)
    {
        this.description = description;
    }

    public String getMuscleGroup()
    {
        return muscleGroup;
    }
    public void setMuscleGroup(String muscleGroup)
    {
        this.muscleGroup = muscleGroup;
    }

    public String getCategory()
    {
        return category;
    }
    public void setCategory(String category)
    {
        this.category = category;
    }

    public String getEquipment()
    {
        return equipment;
    }
    public void setEquipment(String equipment)
    {
        this.equipment = equipment;
    }

    public String getMediaPath()
    {
        return mediaPath;
    }

    public void setMediaPath(String mediaPath)
    {
        this.mediaPath = mediaPath;
    }

    public String getNameAr()
    {
        return nameAr;
    }

    public void setNameAr(String nameAr)
    {
        this.nameAr = nameAr;
    }

    @Override
    public String toString() { return name + " (" + muscleGroup + ", " + equipment + ")"; }
}
