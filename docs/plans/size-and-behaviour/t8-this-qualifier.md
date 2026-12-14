# T8 Drop needless `this.` in the public build (CLOSED, D10: risky)

151 `this.` in the public tree, about -300 tokens. Only safe where no
parameter or local of the same name is in scope; otherwise `this.x = x`
silently becomes a self-assignment that javac accepts. The rewrite must check
scope per method and skip anything unsure; public tests must pass.
**Effect:** up to about -300. **Risk:** medium (silent bug if the scope check
is wrong), so it ships after T7 with its own test that compiled classes are
identical.
