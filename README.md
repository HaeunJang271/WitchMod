# Witch Ward

![Witch Ward banner](docs/witch_ward_banner.png)

Minecraft 1.20.1 Fabric 모드입니다.

- 원소 파편 4종
- 결계석(`ward_stone`)과 에너지/보호 반경

## 최종 마감

- 보스 드롭: 밤의 균열 수호자는 `eclipse_core`(일식의 핵), 잿빛 망령은 `ember_core`(잿불의 핵), 가시 골렘은 `forest_heart`(숲의 심장)를 떨어뜨립니다.
- 최종 무기 `eclipse_scythe`(일식의 낫): 제작대에서 일식의 핵·잿불의 핵·숲의 심장 / 네더라이트 주괴·블레이즈 막대·바람의 파편 / 블레이즈 막대로 만듭니다. 툴팁 공격력은 14, 공격 속도 보정은 -2.0이고 적중하면 위더 II(3초)와 어둠(2초)을 겁니다.
  - 우클릭: 18블록을 관통하는 초승달 참격(마법 피해 12, 위더 I, 쿨다운 3.5초)
  - Shift+우클릭: 주변 5블록 일식 베기(피해 10, 넉백, 체력 2 회복, 쿨다운 10초)
  - 전용 인챈트: `eclipse_edge`(I~V), `crescent_reach`(I~III), `umbra_siphon`(I~II)
- `elemental_wand`(원소 지팡이): 우클릭으로 주문을 씁니다. Shift+우클릭을 짧게 누르면 원소가 바뀌고, 0.5초 누르고 있으면 원소별 궁극기가 나갑니다(쿨다운 8초). 주문과 궁극기는 해당 원소 파편을 하나씩 씁니다.
- `greater_elemental_wand`(강화 원소 지팡이): 제작대나 제단에서 원소 지팡이를 강화합니다. 피해 +40%, 쿨다운 -30%입니다.
- 마녀 그리모어의 조합법 탭에서 모든 제작대 조합법과 제단 의식을 볼 수 있습니다.
- 보스 3종에는 발광 텍스처 `eclipse_guardian_glow.png`, `ashen_wraith_glow.png`, `thorn_golem_glow.png`가 적용됩니다.
- 이변 경고와 웨이브 동안 폭풍과 천둥이 일어나고, 이변이 클리어되거나 중단되거나 실패하면 날씨가 맑아집니다. 웨이브가 바뀔 때마다 피해가 없는 번개가 한 번 연출됩니다.
- 자체 몹 소환: `/witchward summon <몹 ID> [개수]`. ID는 자동 완성으로 볼 수 있고, 아래 신규 몹과 보스도 모두 됩니다.

## 바이옴 보스 확장

- 밤에 나오는 몹 4종: 잿불 임프(네더·산악·사바나), 늪지 수확자(늪), 서리 망령(설원), 공허의 시종(어두운 숲, 이변 2웨이브부터). 네더에서는 시간과 상관없이 나옵니다.
- 바이옴 보스 3종: 소환 아이템을 해당 바이옴의 땅에 우클릭하거나 제단에 바치면 나옵니다. 체력 50% 이하에서 2페이즈가 됩니다.
  - 수렁의 대모(420, `mire_totem`, 늪) → `mire_fang`
  - 극야의 군주(480, `frost_crown`, 설원) → `glacial_sigil`
  - 일식의 파라오(520, `sun_scarab`, 사막·악지) → `solar_relic`
- 전리품 장비: `venom_grimoire_blade`, `boreal_staff`, `eclipse_sun_armor`/`eclipse_sun_crown`, 최종 무기 `astral_scythe`(공격력 +20, 세 갈래 참격, 보스 피해 +50%)
- 스폰·소환 바이옴은 `data/witch_ward/tags/worldgen/biome`, 보스 판정은 `data/witch_ward/tags/entity_types/bosses.json`에서 바꿀 수 있습니다.

## 가이드 HUD

- 화면 오른쪽에 다음 목표를 보여 줍니다. 6단계를 순서대로 자동 진행하고, 끝나면 `★ 자유 탐험` 배지로 바뀝니다.
- `G` 키로 펼침 → 접힘 → 숨김을 바꾸고, 그리모어 화면의 버튼으로도 켜고 끕니다.
- 단계와 조건은 `guide/GuideStage`, `guide/GuideTask`, 문구는 `lang/*.json`의 `guide.witch_ward.*`에서 바꿀 수 있습니다.

모드 목록 아이콘은 `src/main/resources/assets/witch_ward/icon.png`입니다.

## Fabric

빌드: 저장소 루트에서 `.\gradlew.bat build`

결과: `build/libs/witch_ward-0.1.0.jar`

실행: Fabric Loader와 Fabric API가 있는 1.20.1 인스턴스에 넣으면 됩니다.

## Forge

빌드: `forge` 폴더에서 Java 17로 `.\gradlew.bat build`

결과: `forge/build/libs/witch_ward-0.1.0.jar`

실행: Forge 1.20.1 인스턴스에 넣으면 됩니다. 개발 실행은 `.\gradlew.bat runClient`입니다.