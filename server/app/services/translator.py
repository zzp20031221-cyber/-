from app.models.pipeline import TranscriptSegment, TranslationSegment


class MockJaZhTranslator:
    DICTIONARY: dict[str, str] = {
        "今日も暑いな。": "今天也很热啊。",
        "少し休んでから始めよう。": "先休息一下再开始吧。",
        "準備ができたら声をかけて。": "准备好了就叫我。",
        "この場面は後で見返したい。": "这一段我之后还想再看一遍。",
        "ゆっくり話してくれると助かる。": "如果你说慢一点会更容易理解。",
    }

    async def translate(self, *, segments: list[TranscriptSegment]) -> list[TranslationSegment]:
        return [
            TranslationSegment(
                index=segment.index,
                text_zh=self.DICTIONARY.get(segment.text_ja, f"待翻译：{segment.text_ja}"),
            )
            for segment in segments
        ]
