import glob
import re

files = glob.glob("c:/Users/Administrador/Documents/MyPet-development/nms/v1_21_R[56]/**/*.java", recursive=True)
for f in files:
    with open(f, 'r', encoding='utf-8') as file:
        content = file.read()
    orig = content
    content = content.replace("FoliaLib.runLater(() -> {", "FoliaLib.runLater(MyPetApi.getPlugin(), () -> {")
    content = content.replace(", 5, this.getBukkitEntity());", ", 5);")
    content = content.replace("FoliaLib.runLater(this::updateNameTag, 1L, this.getBukkitEntity());", "FoliaLib.runLater(MyPetApi.getPlugin(), this::updateNameTag, 1L);")
    content = content.replace("FoliaLib.runLater(() -> petEntity.setSprinting(false), 25L, petEntity.getBukkitEntity());", "FoliaLib.runLater(MyPetApi.getPlugin(), () -> petEntity.setSprinting(false), 25L);")
    
    if orig != content:
        print(f"Fixed {f}")
        with open(f, 'w', encoding='utf-8') as file:
            file.write(content)
print("Done")
