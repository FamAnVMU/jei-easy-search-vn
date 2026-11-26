# JEI Vietnamese Search (`jei_easy_search_vn`)

Mod Minecraft nhỏ sử dụng NeoForge 26.1.2 và Mixin để mở rộng khả năng tìm kiếm của **Just Enough Items (JEI)**, cho phép tìm vật phẩm, công thức, tooltip, tab sáng tạo bằng **tiếng Việt không dấu** trong khi vẫn giữ nguyên dấu tiếng Việt hiển thị trong game.

## Cơ chế hoạt động

- Trong JEI `29.54.0.123` (Minecraft `26.1.2`), cả quá trình lập chỉ mục (tên vật phẩm, alias, tooltip, tên màu, creative tab) lẫn quá trình chuẩn hóa chuỗi truy vấn người chơi nhập (`IngredientFilter.getElements`) đều đi qua `mezz.jei.common.util.Translator#toLowercaseWithLocale(String)`.
- `TranslatorMixin` chèn vào điểm trả về (`@At("RETURN")`) của `Translator.toLowercaseWithLocale` để loại bỏ dấu tiếng Việt (NFD + xóa `InCombiningDiacriticalMarks` + `đ/Đ -> d/D`) qua `VietnameseNormalizer.removeAccents`.
- `JeiVnSearchMixinPlugin` kiểm tra sự tồn tại của `mezz/jei/common/util/Translator.class` trước khi áp dụng Mixin, giúp game không lỗi nếu khởi động không có JEI.
- Không chỉnh sửa file JAR của JEI, không sửa file ngôn ngữ của Minecraft/mod khác và không thay đổi tên hiển thị hay tooltip.

## Yêu cầu phiên bản

- **Minecraft**: `26.1.2`
- **NeoForge**: `26.1.2.130` trở lên
- **Just Enough Items (JEI)**: `29.54.0.123` (tương thích `29.x` trên MC `26.1.2`)
- **Java**: `25` (để biên dịch và chạy)

## Biên dịch từ mã nguồn

Chạy lệnh sau tại thư mục gốc của dự án (Windows PowerShell / CMD):

```bat
.\gradlew.bat test build
```

File JAR đầu ra sẽ nằm tại:

```text
build/libs/jei_vn_search-1.0.0.jar
```

## Cài đặt

1. Cài đặt **NeoForge 26.1.2** và **JEI** tương ứng cho Minecraft 26.1.2.
2. Sao chép `build/libs/jei_vn_search-1.0.0.jar` vào thư mục `mods/` của Minecraft.
3. Khởi động game và thử gõ từ khóa không dấu vào thanh tìm kiếm JEI (ví dụ: `kiem sat`, `da cuoi`, `duoc`, `tao vang`).
