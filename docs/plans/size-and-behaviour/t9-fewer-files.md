# T9 Fewer small files in the public build (CLOSED, D10: risky)

Each of the 63 public files repeats its imports: 535 import lines, about 4,857
tokens. The `wildcard` and `nested` rewrites already squeeze these; merging
small classes that only one file uses into that file (as nested or
package-private classes) would drop more repeats. Size unknown until a script
lists candidates [guess: a few hundred]. Readability cost for reviewers grows
with each merge, so cap it at clear one-user helpers.
