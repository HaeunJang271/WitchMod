# Witch Ward

![Witch Ward banner](docs/witch_ward_banner.png)

Minecraft 1.20.1 Fabric 모드입니다.

- 원소 파편 4종
- 결계석(`ward_stone`)과 에너지/보호 반경

## 최종 마감

- 보스 드롭: 밤의 균열 수호자는 `eclipse_core`(일식의 핵), 잿빛 망령은 `ember_core`(잿불의 핵), 가시 골렘은 `forest_heart`(숲의 심장)를 떨어뜨립니다.
- 최종 무기 `eclipse_scythe`(일식의 낫): 일식의 핵, 잿불의 핵, 숲의 심장, 네더라이트 주괴, 막대기로 만듭니다. 툴팁 공격력은 +10이고 공격 속도 보정은 -2.2입니다. 적중하면 20% 확률로 위더 I이 3초 동안 걸립니다. 우클릭하면 6초 쿨다운으로 전방 6블록 부채꼴에 피해 8과 넉백을 주는 균열 참격을 날립니다.
- 보스 3종에는 발광 텍스처 `eclipse_guardian_glow.png`, `ashen_wraith_glow.png`, `thorn_golem_glow.png`가 적용됩니다.
- 이변 경고와 웨이브 동안 폭풍과 천둥이 일어나고, 이변이 클리어되거나 중단되거나 실패하면 날씨가 맑아집니다. 웨이브가 바뀔 때마다 피해가 없는 번개가 한 번 연출됩니다.
- 자체 몹 소환: `/witchward summon <eclipse_guardian|ashen_wraith|thorn_golem|familiar> [개수]`

모드 목록 아이콘은 `src/main/resources/assets/witch_ward/icon.png`입니다.

## Fabric

빌드: 저장소 루트에서 `.\gradlew.bat build`

결과: `build/libs/witch_ward-0.1.0.jar`

실행: Fabric Loader와 Fabric API가 있는 1.20.1 인스턴스에 넣으면 됩니다.

## Forge

빌드: `forge` 폴더에서 Java 17로 `.\gradlew.bat build`

결과: `forge/build/libs/witch_ward-0.1.0.jar`

실행: Forge 1.20.1 인스턴스에 넣으면 됩니다. 개발 실행은 `.\gradlew.bat runClient`입니다.