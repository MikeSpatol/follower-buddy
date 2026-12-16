"""Rough replica of the Plugin Hub bot's token count.

Usage: python tools/hub_count.py <tree-dir> [top-n]
Prints 'hub_estimate N' (and the top-n biggest files when top-n > 0).

Counts only src/main/java/**/*.java of the tree, strips comments, and counts
word-piece regex tokens (letters run, digit run, or any other single mark).
That proxy is scaled by 1.06815, calibrated on one point: the 1.5.0 public
commit c452c21, which the Hub bot counted as 188,980. One calibration point
only, so trust differences between two builds more than the total.
"""
import os
import re
import sys

SCALE = 1.06815
BS = chr(92)
TOKEN = re.compile(r'[A-Za-z]+|\d+|[^\sA-Za-z\d]')


def strip(s):
    out = []
    i = 0
    n = len(s)
    while i < n:
        if s.startswith('//', i):
            i = s.find('\n', i)
            i = n if i < 0 else i
        elif s.startswith('/*', i):
            j = s.find('*/', i + 2)
            i = n if j < 0 else j + 2
        elif s[i] in '"\'':
            q = s[i]
            j = i + 1
            while j < n and s[j] != q:
                j += 2 if s[j] == BS else 1
            out.append(s[i:j + 1])
            i = j + 1
        else:
            out.append(s[i])
            i += 1
    return ''.join(out)


def count_tree(root):
    per = {}
    main = os.path.join(root, 'src', 'main', 'java')
    for d, _, names in os.walk(main):
        for name in names:
            if name.endswith('.java'):
                path = os.path.join(d, name)
                with open(path, encoding='utf-8') as f:
                    per[os.path.relpath(path, main)] = len(TOKEN.findall(strip(f.read())))
    return per


if __name__ == '__main__':
    per = count_tree(sys.argv[1])
    print('hub_estimate %d' % round(sum(per.values()) * SCALE))
    top = int(sys.argv[2]) if len(sys.argv) > 2 else 0
    for f, c in sorted(per.items(), key=lambda x: -x[1])[:top]:
        print('%7d %s' % (round(c * SCALE), f))
