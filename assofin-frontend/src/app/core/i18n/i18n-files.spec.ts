import { CODES_WITH_TEXT } from '@core/errors/error-messages';
import { TRANSLATIONS } from '../../../testing/i18n';
import { APP_LANGUAGES } from './languages';

interface Tree {
  [key: string]: string | Tree;
}

function flatten(tree: Tree, prefix = ''): Map<string, string> {
  const keys = new Map<string, string>();
  for (const [key, value] of Object.entries(tree)) {
    if (typeof value === 'string') {
      keys.set(prefix + key, value);
    } else {
      for (const [k, v] of flatten(value, `${prefix}${key}.`)) keys.set(k, v);
    }
  }
  return keys;
}

const placeholders = (text: string): string[] =>
  [...text.matchAll(/{{\s*(\w+)\s*}}/g)].map((m) => m[1]!).sort();

/** FE-07: the translation files can't drift apart. A key added to en.json must be in every file. */
describe('public/i18n files', () => {
  const english = flatten(TRANSLATIONS.en as Tree);

  it('there is one file per app language', () => {
    expect(Object.keys(TRANSLATIONS).sort()).toEqual([...APP_LANGUAGES].sort());
  });

  it.each(APP_LANGUAGES)('%s has exactly the English keys, none empty', (language) => {
    const keys = flatten(TRANSLATIONS[language] as Tree);
    expect([...keys.keys()].sort()).toEqual([...english.keys()].sort());
    expect([...keys].filter(([, text]) => text.trim() === '').map(([key]) => key)).toEqual([]);
  });

  it.each(APP_LANGUAGES)('%s keeps every {{placeholder}} of the English text', (language) => {
    const keys = flatten(TRANSLATIONS[language] as Tree);
    const wrong = [...english].filter(
      ([key, text]) => placeholders(keys.get(key) ?? '').join() !== placeholders(text).join(),
    );
    expect(wrong.map(([key]) => key)).toEqual([]);
  });

  it('every problem code with its own text has one', () => {
    const missing = CODES_WITH_TEXT.filter((code) => !english.has(`errors.${code}`));
    expect(missing).toEqual([]);
  });

  it('every language is named in its own file, so the switcher can list them all', () => {
    const missing = APP_LANGUAGES.filter((code) => !english.has(`language.${code}`));
    expect(missing).toEqual([]);
  });
});
