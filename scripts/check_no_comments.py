import os
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

TEXT_EXTS = {'.java', '.gradle', '.toml', '.yml', '.yaml', '.properties', '.cfg',
             '.accesswidener', '.py', '.json'}
SKIP_FILES = {'LICENSE', 'logo.png'}


def is_toolchain_file(rel):
    parts = rel.split(os.sep)
    if parts[-1] in ('gradlew', 'gradlew.bat'):
        return True
    return len(parts) >= 2 and parts[0] == 'gradle' and parts[1] == 'wrapper'


def lex_c_like(text, single_quotes=True):
    tokens = []
    i = 0
    n = len(text)
    while i < n:
        c = text[i]
        if c == '/' and i + 1 < n and text[i + 1] == '/':
            j = text.find('\n', i)
            if j == -1:
                j = n
            tokens.append(('comment', text[i:j]))
            i = j
            continue
        if c == '/' and i + 1 < n and text[i + 1] == '*':
            j = text.find('*/', i + 2)
            if j == -1:
                tokens.append(('comment', text[i:]))
                i = n
            else:
                tokens.append(('comment', text[i:j + 2]))
                i = j + 2
            continue
        if c == '"':
            j = i + 1
            while j < n:
                if text[j] == '\\':
                    j += 2
                    continue
                if text[j] == '"' or text[j] == '\n':
                    j += 1
                    break
                j += 1
            tokens.append(('str', text[i:j]))
            i = j
            continue
        if c == "'" and single_quotes:
            j = i + 1
            while j < n:
                if text[j] == '\\':
                    j += 2
                    continue
                if text[j] == "'" or text[j] == '\n':
                    j += 1
                    break
                j += 1
            tokens.append(('str', text[i:j]))
            i = j
            continue
        tokens.append(('code', c))
        i += 1
    return tokens


def lex_hash(text):
    tokens = []
    i = 0
    n = len(text)
    while i < n:
        c = text[i]
        if c == '"':
            j = i + 1
            while j < n:
                if text[j] == '\\':
                    j += 2
                    continue
                if text[j] == '"' or text[j] == '\n':
                    j += 1
                    break
                j += 1
            tokens.append(('str', text[i:j]))
            i = j
            continue
        if c == "'":
            j = i + 1
            while j < n:
                if text[j] == '\\':
                    j += 2
                    continue
                if text[j] == "'" or text[j] == '\n':
                    j += 1
                    break
                j += 1
            tokens.append(('str', text[i:j]))
            i = j
            continue
        if c == '#':
            j = text.find('\n', i)
            if j == -1:
                j = n
            tokens.append(('comment', text[i:j]))
            i = j
            continue
        tokens.append(('code', c))
        i += 1
    return tokens


def comments_in(path, text):
    name = os.path.basename(path)
    ext = os.path.splitext(name)[1].lower()
    if name == '.gitignore':
        return [ln for ln in text.splitlines() if ln.lstrip().startswith('#')]
    if ext in ('.java', '.gradle'):
        return [t for k, t in lex_c_like(text) if k == 'comment']
    if ext == '.json':
        return [t for k, t in lex_c_like(text, single_quotes=False) if k == 'comment']
    if ext in ('.toml', '.yml', '.yaml', '.properties', '.cfg', '.accesswidener', '.py'):
        return [t for k, t in lex_hash(text) if k == 'comment']
    return []


def main():
    scanned = 0
    problems = []
    for root, dirs, files in os.walk(ROOT):
        dirs[:] = [d for d in dirs if d not in ('.git', 'build', '.gradle', 'run',
                                                'run-smoke', 'run-smoke-server')]
        for f in files:
            path = os.path.join(root, f)
            rel = os.path.relpath(path, ROOT)
            if is_toolchain_file(rel):
                continue
            name = os.path.basename(path)
            ext = os.path.splitext(name)[1].lower()
            if name not in ('.gitignore',) and ext not in TEXT_EXTS:
                continue
            if name in SKIP_FILES:
                continue
            try:
                with open(path, 'r', encoding='utf-8') as fh:
                    text = fh.read()
            except (UnicodeDecodeError, OSError):
                continue
            scanned += 1
            found = comments_in(path, text)
            if found:
                problems.append((rel, found))
    print('Scanned %d first-party text files' % scanned)
    if problems:
        for rel, found in problems:
            print('COMMENTS FOUND in %s: %d' % (rel, len(found)))
            for c in found[:3]:
                preview = c.replace('\n', ' ')[:100]
                print('    ' + preview)
        print('FAIL: %d files still contain comments' % len(problems))
        sys.exit(1)
    print('PASS: no comments found')


if __name__ == '__main__':
    main()
