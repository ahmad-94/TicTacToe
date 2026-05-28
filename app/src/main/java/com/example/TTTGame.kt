package com.example

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tictactoe.R
import kotlinx.coroutines.delay
import kotlin.random.Random

enum class Win {
    PLAYER,
    AI,
    DRAW
}
@Composable
fun TTTGame(modifier: Modifier) {

    // true - player's turn, false - AI's turn
    var playerTurn by remember { mutableStateOf(true) }

    var win by remember { mutableStateOf<Win?>(null) }

    val moves = remember {
        mutableStateListOf<Boolean?>(
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null
        )
    }


    val onCellClick: (Int) -> Unit = {
        if (playerTurn && moves[it] == null && win == null) {
            moves[it] = true
            playerTurn = false
            win = checkEndGame(moves)
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Text("Tic Tac Toe", fontSize = 32.sp)
        Header(playerTurn)
        Board(
            moves = moves,
            playerTurn = playerTurn,
            onCellClick = onCellClick
        )
        if (!playerTurn && win == null) {
            CircularProgressIndicator(color = Color.Blue, modifier = Modifier.padding(16.dp))
//            val scope = rememberCoroutineScope()
            LaunchedEffect(Unit) {
                delay(1500)
                while (true) {
                    val i = Random.nextInt(9)
                    if (moves[i] == null) {
                        moves[i] = false
                        playerTurn = true
                        win = checkEndGame(moves)
                        break
                    }
                }
            }
        }

        if (win != null) {
            when(win) {
                Win.PLAYER -> { Text("You Won! \uD83C\uDF89", fontSize = 28.sp) }
                Win.AI -> { Text("Ai Won! \uD83D\uDE24", fontSize = 28.sp) }
                Win.DRAW  -> { Text("It's a draw! \uD83D\uDE33", fontSize = 28.sp) }
                else -> {}
            }
        }
        if (win != null) {
            Button(
                onClick = {
                    playerTurn = true
                    win = null
                    for (i in 0..8) {
                        moves[i] = null
                    }
                }
            ) {
                Text("Reset", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun Header(playerTurn: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceAround,
        modifier = Modifier.fillMaxWidth()
    ) {
        val playerBoxColor = if (playerTurn) Color.Red else Color.LightGray
        val aiBoxColor = if (playerTurn) Color.LightGray else Color.Blue
        Box(
            modifier = Modifier
                .width(100.dp)
                .background(playerBoxColor)
        ) {
            Text(
                "User",
                modifier = Modifier
                    .padding(8.dp)
                    .align(Alignment.Center)
            )
        }
        Spacer(modifier = Modifier.padding(50.dp))
        Box(
            modifier = Modifier
                .width(100.dp)
                .background(aiBoxColor)
        ) {
            Text(
                "Ai",
                modifier = Modifier
                    .padding(8.dp)
                    .align(Alignment.Center)
            )
        }
    }
}

@Composable
fun Board(
    moves: List<Boolean?>,
    playerTurn: Boolean,
    onCellClick: (Int) -> Unit,
) {
    Box(
        modifier = Modifier
            .padding(32.dp)
            .aspectRatio(1f)
            .background(Color.LightGray)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize(1f)
            ,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Row(
                modifier = Modifier
                    .height(2.dp)
                    .fillMaxWidth(1f)
                    .background(Color.Black)
            ) { }

            Row(
                modifier = Modifier
                    .height(2.dp)
                    .fillMaxWidth(1f)
                    .background(Color.Black)
            ) { }
        }

        Row(
            modifier = Modifier
                .fillMaxSize(1f)

            ,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(Color.Black)
            ) { }
            Column(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(Color.Black)
            ) { }

        }
        Column(modifier = Modifier.fillMaxSize(1f)) {
            for (i in 0..2) {
                Row(modifier = Modifier.weight(1f)) {
                    for (j in 0..2) {
                        val index = i * 3 + j
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f)
                                .clickable(enabled = playerTurn && moves[index] == null) {
                                    onCellClick(index)
                                }
                        ) {
                            GetComposableFromMove(move = moves[index])
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun GetComposableFromMove(move: Boolean?) {
    when(move) {
        true -> Image(
            painter = painterResource(R.drawable.ic_x),
            contentDescription = null,
            colorFilter = ColorFilter.tint(Color.Red),
            modifier = Modifier.fillMaxSize(1f)

        )
        false -> Image(
            painter = painterResource(R.drawable.ic_o),
            contentDescription = null,
            colorFilter = ColorFilter.tint(Color.Blue),
            modifier = Modifier.fillMaxSize(1f)
        )
        null -> Image(
            painter = painterResource(R.drawable.ic_null),
            contentDescription = null,

            )
    }
}

fun checkEndGame(list: List<Boolean?>): Win? {
    var win: Win? = null
    // if condition for player to be the winner
    if (
    // Rows
        (list[0] == true && list[1] == true && list[2] == true )||
        (list[3] == true && list[4] == true && list[5] == true )||
        (list[6] == true && list[7] == true && list[8] == true)||
        //Columns
        (list[0] == true && list[3] == true && list[6] == true )||
        (list[1] == true && list[4] == true && list[7] == true )||
        (list[2] == true && list[5] == true && list[8] == true )||
        // Crosses
        (list[0] == true && list[4] == true && list[8] == true )||
        (list[2] == true && list[4] == true && list[6] == true )

    )
        win = Win.PLAYER

    // if condition for Ai to be the winner
    if (
    // Rows
        (list[0] == false && list[1] == false && list[2] == false )||
        (list[3] == false && list[4] == false && list[5] == false )||
        (list[6] == false && list[7] == false && list[8] == false)||
        //Columns
        (list[0] == false && list[3] == false && list[6] == false )||
        (list[1] == false && list[4] == false && list[7] == false )||
        (list[2] == false && list[5] == false && list[8] == false )||
        // Crosses
        (list[0] == false && list[4] == false && list[8] == false )||
        (list[2] == false && list[4] == false && list[6] == false )

    )
        win = Win.AI

    if (win == null) {
        var available = false
        for (i in 0..8) {
            if (list[i] == null) {
                available = true
            }
        }
        if (!available) {
            win = Win.DRAW
        }
    }

    return win
}